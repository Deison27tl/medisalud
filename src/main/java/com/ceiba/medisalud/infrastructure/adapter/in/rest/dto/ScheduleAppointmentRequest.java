package com.ceiba.medisalud.infrastructure.adapter.in.rest.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public record ScheduleAppointmentRequest(
        @NotNull(message = "El pacienteId es obligatorio") UUID pacienteId,
        @NotNull(message = "El medicoId es obligatorio") UUID medicoId,
        @NotNull(message = "La fecha y hora es obligatoria") LocalDateTime fechaHora
) {}
