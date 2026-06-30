package com.ceiba.medisalud.application.port.in;

import java.time.LocalDateTime;
import java.util.UUID;

public record RescheduleAppointmentCommand(
        UUID appointmentId,
        LocalDateTime newDateTime
) {}
