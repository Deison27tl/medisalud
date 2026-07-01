package com.ceiba.medisalud.infrastructure.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record CreatePatientRequest(
        @NotBlank(message = "El nombre es obligatorio")   String nombre,
        @NotBlank(message = "El documento es obligatorio") String documento,
        String telefono,
        String email,
        LocalDate fechaNacimiento
) {}
