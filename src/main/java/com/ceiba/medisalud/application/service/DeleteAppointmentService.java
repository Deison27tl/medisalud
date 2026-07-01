package com.ceiba.medisalud.application.service;

import com.ceiba.medisalud.application.port.in.DeleteAppointmentUseCase;
import com.ceiba.medisalud.domain.exception.AppointmentNotFoundException;
import com.ceiba.medisalud.domain.model.appointment.AppointmentId;
import com.ceiba.medisalud.domain.port.out.AppointmentRepositoryPort;

public class DeleteAppointmentService implements DeleteAppointmentUseCase {

    private final AppointmentRepositoryPort appointmentRepository;

    public DeleteAppointmentService(AppointmentRepositoryPort appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    @Override
    public void delete(AppointmentId id) {
        appointmentRepository.findById(id)
                .orElseThrow(() -> new AppointmentNotFoundException(id.toString()));
        appointmentRepository.deleteById(id);
    }
}
