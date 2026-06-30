package com.ceiba.medisalud.application.port.in;

import com.ceiba.medisalud.domain.model.appointment.Appointment;
import com.ceiba.medisalud.domain.model.appointment.AppointmentId;

public interface MarkAppointmentAsAttendedUseCase {
    Appointment markAsAttended(AppointmentId id);
}
