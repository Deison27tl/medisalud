package com.ceiba.medisalud.application.service;

import com.ceiba.medisalud.application.port.in.ListAppointmentsQuery;
import com.ceiba.medisalud.domain.model.appointment.Appointment;
import com.ceiba.medisalud.domain.model.appointment.AppointmentId;
import com.ceiba.medisalud.domain.model.appointment.TimeSlot;
import com.ceiba.medisalud.domain.model.doctor.DoctorId;
import com.ceiba.medisalud.domain.model.patient.PatientId;
import com.ceiba.medisalud.domain.port.out.AppointmentFilter;
import com.ceiba.medisalud.domain.port.out.AppointmentRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListAppointmentsServiceTest {

    @Mock AppointmentRepositoryPort appointmentRepository;

    ListAppointmentsService service;

    @BeforeEach
    void setUp() {
        service = new ListAppointmentsService(appointmentRepository);
    }

    private Appointment buildAppointment() {
        return new Appointment(AppointmentId.generate(), PatientId.generate(), DoctorId.generate(),
                new TimeSlot(LocalDateTime.of(2026, 6, 29, 10, 0)));
    }

    @Test
    void debeRetornarTodasLasCitasSinFiltros() {
        List<Appointment> expected = List.of(buildAppointment(), buildAppointment());
        when(appointmentRepository.findByFilters(any())).thenReturn(expected);

        List<Appointment> result = service.list(new ListAppointmentsQuery(null, null, null, null, null));

        assertThat(result).hasSize(2);
    }

    @Test
    void debePasarFiltrosDeMedicoYPacienteAlPuerto() {
        UUID doctorUuid  = UUID.randomUUID();
        UUID patientUuid = UUID.randomUUID();
        when(appointmentRepository.findByFilters(any())).thenReturn(List.of());

        service.list(new ListAppointmentsQuery(doctorUuid, patientUuid, "PROGRAMADA", null, null));

        ArgumentCaptor<AppointmentFilter> captor = ArgumentCaptor.forClass(AppointmentFilter.class);
        verify(appointmentRepository).findByFilters(captor.capture());

        AppointmentFilter filter = captor.getValue();
        assertThat(filter.doctorId().getValue()).isEqualTo(doctorUuid);
        assertThat(filter.patientId().getValue()).isEqualTo(patientUuid);
        assertThat(filter.status()).isEqualTo(
                com.ceiba.medisalud.domain.model.appointment.AppointmentStatus.PROGRAMADA);
    }

    @Test
    void debePasarFiltroDeRangoFechasAlPuerto() {
        LocalDateTime from = LocalDateTime.of(2026, 6, 29, 0, 0);
        LocalDateTime to   = LocalDateTime.of(2026, 6, 30, 0, 0);
        when(appointmentRepository.findByFilters(any())).thenReturn(List.of());

        service.list(new ListAppointmentsQuery(null, null, null, from, to));

        ArgumentCaptor<AppointmentFilter> captor = ArgumentCaptor.forClass(AppointmentFilter.class);
        verify(appointmentRepository).findByFilters(captor.capture());
        assertThat(captor.getValue().from()).isEqualTo(from);
        assertThat(captor.getValue().to()).isEqualTo(to);
    }

    @Test
    void filtradorConTodosNullPasaNullsAlPuerto() {
        when(appointmentRepository.findByFilters(any())).thenReturn(List.of());

        service.list(new ListAppointmentsQuery(null, null, null, null, null));

        ArgumentCaptor<AppointmentFilter> captor = ArgumentCaptor.forClass(AppointmentFilter.class);
        verify(appointmentRepository).findByFilters(captor.capture());
        AppointmentFilter filter = captor.getValue();
        assertThat(filter.doctorId()).isNull();
        assertThat(filter.patientId()).isNull();
        assertThat(filter.status()).isNull();
    }
}
