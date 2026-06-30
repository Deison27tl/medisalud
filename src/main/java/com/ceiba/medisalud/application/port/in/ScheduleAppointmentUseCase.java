package com.ceiba.medisalud.application.port.in;

import com.ceiba.medisalud.domain.model.appointment.Appointment;

public interface ScheduleAppointmentUseCase {
    Appointment schedule(ScheduleAppointmentCommand command);
}
