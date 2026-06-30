package com.ceiba.medisalud.application.service;

import com.ceiba.medisalud.application.port.in.ListAppointmentsQuery;
import com.ceiba.medisalud.application.port.in.ListAppointmentsUseCase;
import com.ceiba.medisalud.domain.model.appointment.Appointment;
import com.ceiba.medisalud.domain.model.appointment.AppointmentStatus;
import com.ceiba.medisalud.domain.model.doctor.DoctorId;
import com.ceiba.medisalud.domain.model.patient.PatientId;
import com.ceiba.medisalud.domain.port.out.AppointmentFilter;
import com.ceiba.medisalud.domain.port.out.AppointmentRepositoryPort;

import java.util.List;

public class ListAppointmentsService implements ListAppointmentsUseCase {

    private final AppointmentRepositoryPort appointmentRepository;

    public ListAppointmentsService(AppointmentRepositoryPort appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    @Override
    public List<Appointment> list(ListAppointmentsQuery query) {
        DoctorId doctorId = query.doctorId() != null ? DoctorId.of(query.doctorId()) : null;
        PatientId patientId = query.patientId() != null ? PatientId.of(query.patientId()) : null;
        AppointmentStatus status = query.status() != null
                ? AppointmentStatus.valueOf(query.status()) : null;

        return appointmentRepository.findByFilters(
                new AppointmentFilter(doctorId, patientId, status, query.from(), query.to()));
    }
}
