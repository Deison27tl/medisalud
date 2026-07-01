package com.ceiba.medisalud.infrastructure.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateDoctorRequest(
        @NotBlank(message = "El nombre es obligatorio") String nombre,
        @NotBlank(message = "La especialidad es obligatoria") String especialidad,
        String telefono,
        String email
) {}
