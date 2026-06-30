package com.ceiba.medisalud.application.service;

import com.ceiba.medisalud.application.port.in.CancelAppointmentUseCase;
import com.ceiba.medisalud.domain.exception.AppointmentNotFoundException;
import com.ceiba.medisalud.domain.exception.PatientNotFoundException;
import com.ceiba.medisalud.domain.model.appointment.Appointment;
import com.ceiba.medisalud.domain.model.appointment.AppointmentId;
import com.ceiba.medisalud.domain.model.patient.Patient;
import com.ceiba.medisalud.domain.port.out.AppointmentRepositoryPort;
import com.ceiba.medisalud.domain.port.out.ClockPort;
import com.ceiba.medisalud.domain.port.out.PatientRepositoryPort;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

public class CancelAppointmentService implements CancelAppointmentUseCase {

    private final AppointmentRepositoryPort appointmentRepository;
    private final PatientRepositoryPort patientRepository;
    private final ClockPort clock;

    public CancelAppointmentService(
            AppointmentRepositoryPort appointmentRepository,
            PatientRepositoryPort patientRepository,
            ClockPort clock) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.clock = clock;
    }

    @Override
    public Appointment cancel(AppointmentId id) {
        Instant now = clock.now();

        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new AppointmentNotFoundException(id.toString()));

        // RN-05: determinar si es cancelación tardía ANTES de cancelar
        boolean isLate = appointment.isLateCancellation(now);

        appointment.cancel(now);
        appointmentRepository.save(appointment);

        // RN-05: registrar penalización si aplica
        if (isLate) {
            Patient patient = patientRepository.findById(appointment.getPatientId())
                    .orElseThrow(() -> new PatientNotFoundException(
                            appointment.getPatientId().toString()));
            patient.registerPenalty(LocalDateTime.ofInstant(now, ZoneOffset.UTC));
            patientRepository.save(patient);
        }

        return appointment;
    }
}
