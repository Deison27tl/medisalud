package com.ceiba.medisalud.domain.port.out;

import com.ceiba.medisalud.domain.model.appointment.AppointmentStatus;
import com.ceiba.medisalud.domain.model.doctor.DoctorId;
import com.ceiba.medisalud.domain.model.patient.PatientId;

import java.time.LocalDateTime;

public record AppointmentFilter(
        DoctorId doctorId,
        PatientId patientId,
        AppointmentStatus status,
        LocalDateTime from,
        LocalDateTime to
) {}
