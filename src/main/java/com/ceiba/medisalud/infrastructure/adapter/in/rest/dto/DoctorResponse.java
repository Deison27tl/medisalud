package com.ceiba.medisalud.infrastructure.adapter.in.rest.dto;

import com.ceiba.medisalud.domain.model.doctor.Doctor;

import java.util.UUID;

public record DoctorResponse(UUID id, String name, String specialty, String phone, String email) {

    public static DoctorResponse from(Doctor doctor) {
        return new DoctorResponse(
                doctor.getId().getValue(),
                doctor.getName().getValue(),
                doctor.getSpecialty().getValue(),
                doctor.getPhone() != null ? doctor.getPhone().getValue() : null,
                doctor.getEmail() != null ? doctor.getEmail().getValue() : null
        );
    }
}
