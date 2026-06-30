package com.ceiba.medisalud.application.service;

import com.ceiba.medisalud.application.port.in.FindAvailableSlotsUseCase;
import com.ceiba.medisalud.domain.model.appointment.Appointment;
import com.ceiba.medisalud.domain.model.appointment.TimeSlot;
import com.ceiba.medisalud.domain.model.doctor.DoctorId;
import com.ceiba.medisalud.domain.port.out.AppointmentRepositoryPort;
import com.ceiba.medisalud.domain.port.out.HolidayPort;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class FindAvailableSlotsService implements FindAvailableSlotsUseCase {

    private static final LocalTime WORKDAY_START  = LocalTime.of(8, 0);
    private static final LocalTime WEEKDAY_END    = LocalTime.of(18, 0);
    private static final LocalTime SATURDAY_END   = LocalTime.of(13, 0);

    private final AppointmentRepositoryPort appointmentRepository;
    private final HolidayPort holidayPort;

    public FindAvailableSlotsService(AppointmentRepositoryPort appointmentRepository,
                                     HolidayPort holidayPort) {
        this.appointmentRepository = appointmentRepository;
        this.holidayPort = holidayPort;
    }

    @Override
    public List<TimeSlot> findAvailable(DoctorId doctorId, LocalDate from, LocalDate to) {
        Set<LocalDateTime> occupied = appointmentRepository
                .findByDoctorAndDateRange(doctorId, from.atStartOfDay(), to.plusDays(1).atStartOfDay())
                .stream()
                .filter(Appointment::isActive)
                .map(a -> a.getSlot().getValue())
                .collect(Collectors.toSet());

        List<TimeSlot> available = new ArrayList<>();
        LocalDate current = from;
        while (!current.isAfter(to)) {
            if (current.getDayOfWeek() != DayOfWeek.SUNDAY && !holidayPort.isHoliday(current)) {
                LocalTime end = current.getDayOfWeek() == DayOfWeek.SATURDAY
                        ? SATURDAY_END : WEEKDAY_END;
                LocalTime time = WORKDAY_START;
                while (time.isBefore(end)) {
                    LocalDateTime dt = LocalDateTime.of(current, time);
                    if (!occupied.contains(dt)) {
                        available.add(new TimeSlot(dt));
                    }
                    time = time.plusMinutes(30);
                }
            }
            current = current.plusDays(1);
        }
        return available;
    }
}
