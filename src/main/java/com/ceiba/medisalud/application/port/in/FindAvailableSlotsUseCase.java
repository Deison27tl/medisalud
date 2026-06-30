package com.ceiba.medisalud.application.port.in;

import com.ceiba.medisalud.domain.model.appointment.TimeSlot;
import com.ceiba.medisalud.domain.model.doctor.DoctorId;

import java.time.LocalDate;
import java.util.List;

public interface FindAvailableSlotsUseCase {
    List<TimeSlot> findAvailable(DoctorId doctorId, LocalDate from, LocalDate to);
}
