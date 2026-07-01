package com.ceiba.medisalud.infrastructure.adapter.in.rest.dto;

import com.ceiba.medisalud.domain.model.appointment.Appointment;

import java.time.LocalDateTime;
import java.util.UUID;

public record AppointmentResponse(
        UUID id,
        UUID patientId,
        UUID doctorId,
        LocalDateTime dateTime,
        String status,
        LocalDateTime cancelledAt
) {

    public static AppointmentResponse from(Appointment a) {
        return new AppointmentResponse(
                a.getId().getValue(),
                a.getPatientId().getValue(),
                a.getDoctorId().getValue(),
                a.getSlot().getValue(),
                a.getStatus().name(),
                a.getCancelledAt()
        );
    }
}
