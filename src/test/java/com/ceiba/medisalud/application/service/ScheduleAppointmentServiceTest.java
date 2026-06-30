package com.ceiba.medisalud.application.service;

import com.ceiba.medisalud.application.port.in.ScheduleAppointmentCommand;
import com.ceiba.medisalud.domain.exception.DoctorNotFoundException;
import com.ceiba.medisalud.domain.exception.InvalidSlotException;
import com.ceiba.medisalud.domain.exception.PatientBlockedException;
import com.ceiba.medisalud.domain.exception.PatientNotFoundException;
import com.ceiba.medisalud.domain.exception.PatientSlotConflictException;
import com.ceiba.medisalud.domain.exception.SlotNotAvailableException;
import com.ceiba.medisalud.domain.model.appointment.Appointment;
import com.ceiba.medisalud.domain.model.appointment.AppointmentId;
import com.ceiba.medisalud.domain.model.appointment.AppointmentStatus;
import com.ceiba.medisalud.domain.model.appointment.TimeSlot;
import com.ceiba.medisalud.domain.model.doctor.Doctor;
import com.ceiba.medisalud.domain.model.doctor.DoctorId;
import com.ceiba.medisalud.domain.model.doctor.Specialty;
import com.ceiba.medisalud.domain.model.patient.IdentityDocument;
import com.ceiba.medisalud.domain.model.patient.Patient;
import com.ceiba.medisalud.domain.model.patient.PatientId;
import com.ceiba.medisalud.domain.model.shared.Email;
import com.ceiba.medisalud.domain.model.shared.FullName;
import com.ceiba.medisalud.domain.model.shared.PhoneNumber;
import com.ceiba.medisalud.domain.port.out.AppointmentRepositoryPort;
import com.ceiba.medisalud.domain.port.out.ClockPort;
import com.ceiba.medisalud.domain.port.out.DoctorRepositoryPort;
import com.ceiba.medisalud.domain.port.out.HolidayPort;
import com.ceiba.medisalud.domain.port.out.PatientRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScheduleAppointmentServiceTest {

    @Mock AppointmentRepositoryPort appointmentRepository;
    @Mock DoctorRepositoryPort      doctorRepository;
    @Mock PatientRepositoryPort     patientRepository;
    @Mock HolidayPort               holidayPort;
    @Mock ClockPort                 clock;

    ScheduleAppointmentService service;

    private static final LocalDateTime SLOT_DT = LocalDateTime.of(2026, 6, 29, 10, 0); // Lunes
    private static final Instant       NOW     = Instant.parse("2026-06-28T12:00:00Z");

    private Doctor  doctor;
    private Patient patient;
    private UUID    doctorUuid;
    private UUID    patientUuid;

    @BeforeEach
    void setUp() {
        service = new ScheduleAppointmentService(
                appointmentRepository, doctorRepository, patientRepository, holidayPort, clock);

        doctorUuid  = UUID.randomUUID();
        patientUuid = UUID.randomUUID();

        doctor = new Doctor(DoctorId.of(doctorUuid),
                new FullName("Dra. Maria Gonzalez"), new Specialty("Cardiologia"),
                new PhoneNumber("555-1001"), new Email("maria@medisalud.com"));

        patient = new Patient(PatientId.of(patientUuid),
                new FullName("Carlos Ruiz"), new IdentityDocument("1234567"),
                new PhoneNumber("3001234567"), new Email("carlos@test.com"),
                null, LocalDate.of(2026, 6, 28));
    }

    // ── Helpers de stubbing: cada test invoca solo los que necesita ─────────

    private void stubHolidayFree() {
        when(holidayPort.isHoliday(any())).thenReturn(false);
    }

    private void stubDoctorFound() {
        when(doctorRepository.findById(any())).thenReturn(Optional.of(doctor));
    }

    private void stubPatientFound() {
        when(patientRepository.findById(any())).thenReturn(Optional.of(patient));
    }

    private void stubClock() {
        when(clock.now()).thenReturn(NOW);
    }

    private void stubNoActiveAppointments() {
        when(appointmentRepository.findActiveByDoctorAndSlot(any(), any())).thenReturn(List.of());
        when(appointmentRepository.findActiveByPatientAndSlot(any(), any())).thenReturn(List.of());
    }

    /** Stubs necesarios hasta validar patient.isBlocked (inclusive). */
    private void stubBaseValidation() {
        stubHolidayFree();
        stubDoctorFound();
        stubPatientFound();
        stubClock();
    }

    /** Todos los stubs para el camino feliz completo. */
    private void stubForHappyPath() {
        stubBaseValidation();
        stubNoActiveAppointments();
        when(appointmentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    private ScheduleAppointmentCommand validCommand() {
        return new ScheduleAppointmentCommand(patientUuid, doctorUuid, SLOT_DT);
    }

    // ── Tests ───────────────────────────────────────────────────────────────

    @Test
    void debeProgramarCitaEnFranjaValida() {
        stubForHappyPath();

        Appointment result = service.schedule(validCommand());

        assertThat(result.getStatus()).isEqualTo(AppointmentStatus.PROGRAMADA);
        assertThat(result.getSlot().getValue()).isEqualTo(SLOT_DT);
        verify(appointmentRepository).save(any());
    }

    @Test
    void debeRechazarFranjaEnFestivo() {
        // Solo necesitamos que holidayPort devuelva true; lanza antes de llegar a los repos
        when(holidayPort.isHoliday(any())).thenReturn(true);

        assertThatThrownBy(() -> service.schedule(validCommand()))
                .isInstanceOf(InvalidSlotException.class)
                .hasMessageContaining("festivo");
    }

    @Test
    void debeRechazarFranjaEnDomingo() {
        // TimeSlot lanza antes de que se llame cualquier puerto
        ScheduleAppointmentCommand cmd = new ScheduleAppointmentCommand(
                patientUuid, doctorUuid, LocalDateTime.of(2026, 6, 28, 10, 0)); // domingo

        assertThatThrownBy(() -> service.schedule(cmd))
                .isInstanceOf(InvalidSlotException.class);
    }

    @Test
    void debeRechazarSiMedicoNoExiste() {
        stubHolidayFree();
        when(doctorRepository.findById(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.schedule(validCommand()))
                .isInstanceOf(DoctorNotFoundException.class);
    }

    @Test
    void debeRechazarSiPacienteNoExiste() {
        stubHolidayFree();
        stubDoctorFound();
        when(patientRepository.findById(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.schedule(validCommand()))
                .isInstanceOf(PatientNotFoundException.class);
    }

    @Test
    void debeRechazarPacienteConTresPenalizacionesRecientes_RN05() {
        stubBaseValidation();
        patient.registerPenalty(LocalDateTime.ofInstant(NOW.minusSeconds(86400), ZoneOffset.UTC));
        patient.registerPenalty(LocalDateTime.ofInstant(NOW.minusSeconds(86400 * 2L), ZoneOffset.UTC));
        patient.registerPenalty(LocalDateTime.ofInstant(NOW.minusSeconds(86400 * 3L), ZoneOffset.UTC));

        assertThatThrownBy(() -> service.schedule(validCommand()))
                .isInstanceOf(PatientBlockedException.class);
        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void debePermitirAgendarConDosPenalizaciones_RN05() {
        stubForHappyPath();
        patient.registerPenalty(LocalDateTime.ofInstant(NOW.minusSeconds(86400), ZoneOffset.UTC));
        patient.registerPenalty(LocalDateTime.ofInstant(NOW.minusSeconds(86400 * 2L), ZoneOffset.UTC));

        assertThatCode(() -> service.schedule(validCommand())).doesNotThrowAnyException();
    }

    @Test
    void debeRechazarConflictoHorarioMedico_RN02() {
        stubBaseValidation();
        Appointment existing = new Appointment(AppointmentId.generate(),
                PatientId.generate(), DoctorId.of(doctorUuid), new TimeSlot(SLOT_DT));
        when(appointmentRepository.findActiveByDoctorAndSlot(any(), any()))
                .thenReturn(List.of(existing));

        assertThatThrownBy(() -> service.schedule(validCommand()))
                .isInstanceOf(SlotNotAvailableException.class);
    }

    @Test
    void debeRechazarConflictoHorarioPaciente_RN04() {
        stubBaseValidation();
        when(appointmentRepository.findActiveByDoctorAndSlot(any(), any())).thenReturn(List.of());
        Appointment existing = new Appointment(AppointmentId.generate(),
                PatientId.of(patientUuid), DoctorId.generate(), new TimeSlot(SLOT_DT));
        when(appointmentRepository.findActiveByPatientAndSlot(any(), any()))
                .thenReturn(List.of(existing));

        assertThatThrownBy(() -> service.schedule(validCommand()))
                .isInstanceOf(PatientSlotConflictException.class);
    }
}
