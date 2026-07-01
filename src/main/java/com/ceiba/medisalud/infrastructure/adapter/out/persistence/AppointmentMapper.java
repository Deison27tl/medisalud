package com.ceiba.medisalud.infrastructure.adapter.out.persistence;

import com.ceiba.medisalud.domain.model.appointment.Appointment;
import com.ceiba.medisalud.domain.model.appointment.AppointmentId;
import com.ceiba.medisalud.domain.model.appointment.TimeSlot;
import com.ceiba.medisalud.domain.model.doctor.DoctorId;
import com.ceiba.medisalud.domain.model.patient.PatientId;

class AppointmentMapper {

    private AppointmentMapper() {}

    static Appointment toDomain(AppointmentJpaEntity e) {
        return Appointment.reconstruct(
                AppointmentId.of(e.getId()),
                PatientId.of(e.getPatientId()),
                DoctorId.of(e.getDoctorId()),
                new TimeSlot(e.getFechaHora()),
                e.getStatus(),
                e.getCancelledAt()
        );
    }

    static AppointmentJpaEntity toEntity(Appointment a) {
        AppointmentJpaEntity entity = new AppointmentJpaEntity();
        entity.setId(a.getId().getValue());
        entity.setPatientId(a.getPatientId().getValue());
        entity.setDoctorId(a.getDoctorId().getValue());
        entity.setFechaHora(a.getSlot().getValue());
        entity.setStatus(a.getStatus());
        entity.setCancelledAt(a.getCancelledAt());
        return entity;
    }
}
