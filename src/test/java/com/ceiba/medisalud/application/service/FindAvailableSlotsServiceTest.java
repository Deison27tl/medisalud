package com.ceiba.medisalud.application.service;

import com.ceiba.medisalud.domain.model.appointment.Appointment;
import com.ceiba.medisalud.domain.model.appointment.AppointmentId;
import com.ceiba.medisalud.domain.model.appointment.TimeSlot;
import com.ceiba.medisalud.domain.model.doctor.DoctorId;
import com.ceiba.medisalud.domain.model.patient.PatientId;
import com.ceiba.medisalud.domain.port.out.AppointmentRepositoryPort;
import com.ceiba.medisalud.domain.port.out.HolidayPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FindAvailableSlotsServiceTest {

    @Mock AppointmentRepositoryPort appointmentRepository;
    @Mock HolidayPort holidayPort;

    FindAvailableSlotsService service;

    private DoctorId doctorId;

    // Lunes 2026-06-29 (semana de prueba)
    private static final LocalDate MONDAY    = LocalDate.of(2026, 6, 29);
    private static final LocalDate SATURDAY  = LocalDate.of(2026, 7, 4);
    private static final LocalDate SUNDAY    = LocalDate.of(2026, 7, 5);

    @BeforeEach
    void setUp() {
        service   = new FindAvailableSlotsService(appointmentRepository, holidayPort);
        doctorId  = DoctorId.generate();

        when(holidayPort.isHoliday(any())).thenReturn(false);
        when(appointmentRepository.findByDoctorAndDateRange(any(), any(), any()))
                .thenReturn(List.of());
    }

    @Test
    void lunesTotalDeFranjasEs20() {
        // Lunes: 08:00-17:30 = 20 franjas de 30 min
        List<TimeSlot> slots = service.findAvailable(doctorId, MONDAY, MONDAY);
        assertThat(slots).hasSize(20);
    }

    @Test
    void sabadoTotalDeFranjasEs10() {
        // Sabado: 08:00-12:30 = 10 franjas
        List<TimeSlot> slots = service.findAvailable(doctorId, SATURDAY, SATURDAY);
        assertThat(slots).hasSize(10);
    }

    @Test
    void domingoNoGeneraFranjas() {
        List<TimeSlot> slots = service.findAvailable(doctorId, SUNDAY, SUNDAY);
        assertThat(slots).isEmpty();
    }

    @Test
    void festivoNoGeneraFranjas() {
        when(holidayPort.isHoliday(MONDAY)).thenReturn(true);
        List<TimeSlot> slots = service.findAvailable(doctorId, MONDAY, MONDAY);
        assertThat(slots).isEmpty();
    }

    @Test
    void franjaOcupadaPorMedicoNoAparece() {
        // Una cita activa en 10:00 del lunes
        LocalDateTime occupiedDt = LocalDateTime.of(2026, 6, 29, 10, 0);
        Appointment occupied = new Appointment(AppointmentId.generate(),
                PatientId.generate(), doctorId, new TimeSlot(occupiedDt));

        when(appointmentRepository.findByDoctorAndDateRange(any(), any(), any()))
                .thenReturn(List.of(occupied));

        List<TimeSlot> slots = service.findAvailable(doctorId, MONDAY, MONDAY);

        assertThat(slots).hasSize(19);
        assertThat(slots.stream().map(TimeSlot::getValue))
                .doesNotContain(occupiedDt);
    }

    @Test
    void primeroYUltimoSlotDeLunesCorrectos() {
        List<TimeSlot> slots = service.findAvailable(doctorId, MONDAY, MONDAY);
        assertThat(slots.get(0).getValue()).isEqualTo(LocalDateTime.of(2026, 6, 29, 8, 0));
        assertThat(slots.get(slots.size() - 1).getValue())
                .isEqualTo(LocalDateTime.of(2026, 6, 29, 17, 30));
    }

    @Test
    void rangoVariosDiasCuentaFranjasSinDomingos() {
        // Lun-Dom = Lun(20) + Mar(20) + Mie(20) + Jue(20) + Vie(20) + Sab(10) + Dom(0) = 110
        LocalDate sunday = MONDAY.plusDays(6);
        List<TimeSlot> slots = service.findAvailable(doctorId, MONDAY, sunday);
        assertThat(slots).hasSize(110);
    }
}
