package com.ceiba.medisalud.application.port.in;

import com.ceiba.medisalud.domain.model.appointment.Appointment;

public interface RescheduleAppointmentUseCase {
    Appointment reschedule(RescheduleAppointmentCommand command);
}
