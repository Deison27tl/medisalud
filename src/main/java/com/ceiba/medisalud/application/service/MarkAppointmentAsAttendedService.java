package com.ceiba.medisalud.application.service;

import com.ceiba.medisalud.application.port.in.MarkAppointmentAsAttendedUseCase;
import com.ceiba.medisalud.domain.exception.AppointmentNotFoundException;
import com.ceiba.medisalud.domain.model.appointment.Appointment;
import com.ceiba.medisalud.domain.model.appointment.AppointmentId;
import com.ceiba.medisalud.domain.port.out.AppointmentRepositoryPort;

public class MarkAppointmentAsAttendedService implements MarkAppointmentAsAttendedUseCase {

    private final AppointmentRepositoryPort appointmentRepository;

    public MarkAppointmentAsAttendedService(AppointmentRepositoryPort appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    @Override
    public Appointment markAsAttended(AppointmentId id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new AppointmentNotFoundException(id.toString()));
        appointment.markAsAttended();
        return appointmentRepository.save(appointment);
    }
}
