package com.ceiba.medisalud.application.service;

import com.ceiba.medisalud.application.port.in.CancelAppointmentUseCase;
import com.ceiba.medisalud.application.port.in.RescheduleAppointmentCommand;
import com.ceiba.medisalud.application.port.in.ScheduleAppointmentCommand;
import com.ceiba.medisalud.application.port.in.ScheduleAppointmentUseCase;
import com.ceiba.medisalud.domain.exception.AppointmentNotFoundException;
import com.ceiba.medisalud.domain.exception.SlotNotAvailableException;
import com.ceiba.medisalud.domain.model.appointment.Appointment;
import com.ceiba.medisalud.domain.model.appointment.AppointmentId;
import com.ceiba.medisalud.domain.model.appointment.AppointmentStatus;
import com.ceiba.medisalud.domain.model.appointment.TimeSlot;
import com.ceiba.medisalud.domain.model.doctor.DoctorId;
import com.ceiba.medisalud.domain.model.patient.PatientId;
import com.ceiba.medisalud.domain.port.out.AppointmentRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RescheduleAppointmentServiceTest {

    @Mock AppointmentRepositoryPort appointmentRepository;
    @Mock CancelAppointmentUseCase  cancelAppointmentUseCase;
    @Mock ScheduleAppointmentUseCase scheduleAppointmentUseCase;

    RescheduleAppointmentService service;

    private static final LocalDateTime OLD_SLOT = LocalDateTime.of(2026, 6, 29, 10, 0);
    private static final LocalDateTime NEW_SLOT = LocalDateTime.of(2026, 6, 30, 11, 0); // martes

    private AppointmentId appointmentId;
    private PatientId     patientId;
    private DoctorId      doctorId;
    private Appointment   existingAppointment;

    @BeforeEach
    void setUp() {
        service = new RescheduleAppointmentService(
                appointmentRepository, cancelAppointmentUseCase, scheduleAppointmentUseCase);

        patientId     = PatientId.generate();
        doctorId      = DoctorId.generate();
        appointmentId = AppointmentId.generate();

        existingAppointment = new Appointment(appointmentId, patientId, doctorId,
                new TimeSlot(OLD_SLOT));
    }

    private void stubFindExisting() {
        when(appointmentRepository.findById(appointmentId))
                .thenReturn(Optional.of(existingAppointment));
    }

    @Test
    void reprogramacionExitosa_cancelaYCreaNuevaCita() {
        stubFindExisting();
        Appointment newAppointment = new Appointment(AppointmentId.generate(),
                patientId, doctorId, new TimeSlot(NEW_SLOT));

        when(cancelAppointmentUseCase.cancel(appointmentId)).thenReturn(existingAppointment);
        when(scheduleAppointmentUseCase.schedule(any())).thenReturn(newAppointment);

        Appointment result = service.reschedule(
                new RescheduleAppointmentCommand(appointmentId.getValue(), NEW_SLOT));

        assertThat(result.getSlot().getValue()).isEqualTo(NEW_SLOT);
        verify(cancelAppointmentUseCase).cancel(appointmentId);
        verify(scheduleAppointmentUseCase).schedule(any(ScheduleAppointmentCommand.class));
    }

    @Test
    void reprogramacionFallida_nuevaFranjaOcupada_propagaExcepcion() {
        stubFindExisting();
        when(cancelAppointmentUseCase.cancel(any())).thenReturn(existingAppointment);
        when(scheduleAppointmentUseCase.schedule(any()))
                .thenThrow(new SlotNotAvailableException("Franja ocupada"));

        assertThatThrownBy(() -> service.reschedule(
                new RescheduleAppointmentCommand(appointmentId.getValue(), NEW_SLOT)))
                .isInstanceOf(SlotNotAvailableException.class);

        // Cancel fue llamado pero el scheduling fallo: @Transactional en infra revierte
        verify(cancelAppointmentUseCase).cancel(any());
    }

    @Test
    void debeRechazarSiCitaOriginalNoExiste() {
        when(appointmentRepository.findById(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.reschedule(
                new RescheduleAppointmentCommand(UUID.randomUUID(), NEW_SLOT)))
                .isInstanceOf(AppointmentNotFoundException.class);

        verifyNoInteractions(cancelAppointmentUseCase, scheduleAppointmentUseCase);
    }

    @Test
    void reprogramacionPasaIdsCorrectosPacienteYMedicoAlNuevoSchedule() {
        stubFindExisting();
        Appointment newAppointment = new Appointment(AppointmentId.generate(),
                patientId, doctorId, new TimeSlot(NEW_SLOT));

        when(cancelAppointmentUseCase.cancel(any())).thenReturn(existingAppointment);
        when(scheduleAppointmentUseCase.schedule(any())).thenReturn(newAppointment);

        service.reschedule(new RescheduleAppointmentCommand(appointmentId.getValue(), NEW_SLOT));

        verify(scheduleAppointmentUseCase).schedule(argThat(cmd ->
                cmd.patientId().equals(patientId.getValue()) &&
                cmd.doctorId().equals(doctorId.getValue()) &&
                cmd.dateTime().equals(NEW_SLOT)));
    }
}
