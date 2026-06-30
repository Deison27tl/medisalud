package com.ceiba.medisalud.application.service;

import com.ceiba.medisalud.domain.exception.AppointmentNotFoundException;
import com.ceiba.medisalud.domain.model.appointment.Appointment;
import com.ceiba.medisalud.domain.model.appointment.AppointmentId;
import com.ceiba.medisalud.domain.model.appointment.AppointmentStatus;
import com.ceiba.medisalud.domain.model.appointment.TimeSlot;
import com.ceiba.medisalud.domain.model.doctor.DoctorId;
import com.ceiba.medisalud.domain.model.patient.IdentityDocument;
import com.ceiba.medisalud.domain.model.patient.Patient;
import com.ceiba.medisalud.domain.model.patient.PatientId;
import com.ceiba.medisalud.domain.model.shared.Email;
import com.ceiba.medisalud.domain.model.shared.FullName;
import com.ceiba.medisalud.domain.model.shared.PhoneNumber;
import com.ceiba.medisalud.domain.port.out.AppointmentRepositoryPort;
import com.ceiba.medisalud.domain.port.out.ClockPort;
import com.ceiba.medisalud.domain.port.out.PatientRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CancelAppointmentServiceTest {

    @Mock AppointmentRepositoryPort appointmentRepository;
    @Mock PatientRepositoryPort patientRepository;
    @Mock ClockPort clock;

    CancelAppointmentService service;

    private static final LocalDateTime SLOT_DT      = LocalDateTime.of(2026, 6, 29, 10, 0);
    private static final Instant       SLOT_INSTANT = Instant.parse("2026-06-29T10:00:00Z");

    private PatientId     patientId;
    private AppointmentId appointmentId;
    private Appointment   appointment;
    private Patient       patient;

    @BeforeEach
    void setUp() {
        service = new CancelAppointmentService(appointmentRepository, patientRepository, clock);

        patientId     = PatientId.generate();
        appointmentId = AppointmentId.generate();
        appointment   = new Appointment(appointmentId, patientId, DoctorId.generate(),
                new TimeSlot(SLOT_DT));

        patient = new Patient(patientId,
                new FullName("Carlos Ruiz"), new IdentityDocument("1234567"),
                new PhoneNumber("3001234567"), new Email("carlos@test.com"),
                null, LocalDate.of(2026, 6, 28));
    }

    // ── Helpers: cada test declara solo los stubs que realmente usa ────────

    private void stubFindAppointment() {
        when(appointmentRepository.findById(appointmentId)).thenReturn(Optional.of(appointment));
    }

    private void stubSaveAppointment() {
        when(appointmentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    private void stubPatientForPenalty() {
        when(patientRepository.findById(patientId)).thenReturn(Optional.of(patient));
        when(patientRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    // === Cancelacion a tiempo (>= 2h antes): sin penalizacion ===

    @Test
    void cancelacionConMasDe2h_noGeneraPenalizacion() {
        stubFindAppointment();
        stubSaveAppointment();
        when(clock.now()).thenReturn(SLOT_INSTANT.minusSeconds(2 * 3600 + 60));

        Appointment result = service.cancel(appointmentId);

        assertThat(result.getStatus()).isEqualTo(AppointmentStatus.CANCELADA);
        verifyNoInteractions(patientRepository);
    }

    @Test
    void cancelacionEnLimiteExacto2h_noGeneraPenalizacion() {
        stubFindAppointment();
        stubSaveAppointment();
        // Exactamente 2h antes: NO tardia (limite es < 2h)
        when(clock.now()).thenReturn(SLOT_INSTANT.minusSeconds(2 * 3600));

        service.cancel(appointmentId);

        verifyNoInteractions(patientRepository);
    }

    // === Cancelacion tardia (< 2h antes): genera penalizacion ===

    @Test
    void cancelacionTardia_1h59min_generaPenalizacion() {
        stubFindAppointment();
        stubSaveAppointment();
        stubPatientForPenalty();
        // 1h59min antes: tardia
        when(clock.now()).thenReturn(SLOT_INSTANT.minusSeconds(60 * 60 + 59 * 60));

        service.cancel(appointmentId);

        ArgumentCaptor<Patient> captor = ArgumentCaptor.forClass(Patient.class);
        verify(patientRepository).save(captor.capture());
        assertThat(captor.getValue().getPenalties()).hasSize(1);
    }

    @Test
    void cancelacionTardia_acumulaTresPenalizaciones_pacienteBloqueado() {
        stubFindAppointment();
        stubSaveAppointment();
        stubPatientForPenalty();
        Instant now = SLOT_INSTANT.minusSeconds(3600); // 1h antes: tardia
        when(clock.now()).thenReturn(now);

        // 2 penalizaciones previas -> despues de esta: 3 -> bloqueado
        patient.registerPenalty(LocalDateTime.ofInstant(now.minusSeconds(86400), ZoneOffset.UTC));
        patient.registerPenalty(LocalDateTime.ofInstant(now.minusSeconds(86400 * 2L), ZoneOffset.UTC));

        service.cancel(appointmentId);

        assertThat(patient.isBlocked(now)).isTrue();
    }

    @Test
    void cancelacionTardia_conSoloDosTotal_pacienteNoBloqueado() {
        stubFindAppointment();
        stubSaveAppointment();
        stubPatientForPenalty();
        Instant now = SLOT_INSTANT.minusSeconds(3600); // tardia
        when(clock.now()).thenReturn(now);

        // 1 previa -> despues de esta: 2 -> no bloqueado
        patient.registerPenalty(LocalDateTime.ofInstant(now.minusSeconds(86400), ZoneOffset.UTC));

        service.cancel(appointmentId);

        assertThat(patient.isBlocked(now)).isFalse();
    }

    @Test
    void debeRechazarSiCitaNoExiste() {
        // Solo stubbing de findById que retorna empty
        when(appointmentRepository.findById(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.cancel(AppointmentId.generate()))
                .isInstanceOf(AppointmentNotFoundException.class);
    }

    @Test
    void cancelacionCambiaEstadoYRegistraCancelledAt() {
        stubFindAppointment();
        stubSaveAppointment();
        when(clock.now()).thenReturn(SLOT_INSTANT.minusSeconds(3 * 3600));

        Appointment result = service.cancel(appointmentId);

        assertThat(result.getStatus()).isEqualTo(AppointmentStatus.CANCELADA);
        assertThat(result.getCancelledAt()).isNotNull();
    }
}
