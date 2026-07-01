package com.ceiba.medisalud.application.port.in;

import com.ceiba.medisalud.domain.model.appointment.AppointmentId;

public interface DeleteAppointmentUseCase {
    void delete(AppointmentId id);
}
