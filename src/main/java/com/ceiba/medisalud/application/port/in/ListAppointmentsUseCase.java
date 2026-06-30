package com.ceiba.medisalud.application.port.in;

import com.ceiba.medisalud.domain.model.appointment.Appointment;

import java.util.List;

public interface ListAppointmentsUseCase {
    List<Appointment> list(ListAppointmentsQuery query);
}
