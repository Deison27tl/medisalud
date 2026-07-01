package com.ceiba.medisalud.infrastructure.adapter.in.rest.dto;

import com.ceiba.medisalud.domain.model.patient.Patient;

import java.time.LocalDate;
import java.util.UUID;

public record PatientResponse(UUID id, String name, String document,
                               String phone, String email, LocalDate birthDate) {

    public static PatientResponse from(Patient patient) {
        return new PatientResponse(
                patient.getId().getValue(),
                patient.getName().getValue(),
                patient.getDocument().getValue(),
                patient.getPhone() != null ? patient.getPhone().getValue() : null,
                patient.getEmail() != null ? patient.getEmail().getValue() : null,
                patient.getBirthDate()
        );
    }
}
