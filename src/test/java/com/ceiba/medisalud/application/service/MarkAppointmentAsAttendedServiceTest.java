package com.ceiba.medisalud.application.service;

import com.ceiba.medisalud.domain.exception.AppointmentNotFoundException;
import com.ceiba.medisalud.domain.exception.InvalidStateTransitionException;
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

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MarkAppointmentAsAttendedServiceTest {

    @Mock AppointmentRepositoryPort appointmentRepository;

    MarkAppointmentAsAttendedService service;

    private AppointmentId appointmentId;
    private Appointment   appointment;

    @BeforeEach
    void setUp() {
        service = new MarkAppointmentAsAttendedService(appointmentRepository);

        appointmentId = AppointmentId.generate();
        appointment = new Appointment(appointmentId, PatientId.generate(), DoctorId.generate(),
                new TimeSlot(LocalDateTime.of(2026, 6, 29, 10, 0)));

    }

    @Test
    void debeCambiarEstadoAAtendida() {
        when(appointmentRepository.findById(appointmentId)).thenReturn(Optional.of(appointment));
        when(appointmentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Appointment result = service.markAsAttended(appointmentId);

        assertThat(result.getStatus()).isEqualTo(AppointmentStatus.ATENDIDA);
        verify(appointmentRepository).save(appointment);
    }

    @Test
    void debeRechazarSiCitaNoExiste() {
        when(appointmentRepository.findById(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.markAsAttended(appointmentId))
                .isInstanceOf(AppointmentNotFoundException.class);
        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void debeRechazarSiCitaEstaCancelada() {
        appointment.cancel(Instant.now());
        when(appointmentRepository.findById(appointmentId)).thenReturn(Optional.of(appointment));

        assertThatThrownBy(() -> service.markAsAttended(appointmentId))
                .isInstanceOf(InvalidStateTransitionException.class);
        verify(appointmentRepository, never()).save(any());
    }
}
