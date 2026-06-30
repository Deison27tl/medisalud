package com.ceiba.medisalud.application.port.in;

import com.ceiba.medisalud.domain.model.appointment.Appointment;
import com.ceiba.medisalud.domain.model.appointment.AppointmentId;

public interface CancelAppointmentUseCase {
    Appointment cancel(AppointmentId id);
}
