package com.ceiba.medisalud.infrastructure.adapter.in.rest.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record RescheduleAppointmentRequest(
        @NotNull(message = "La nueva fecha y hora es obligatoria") LocalDateTime nuevaFechaHora
) {}
