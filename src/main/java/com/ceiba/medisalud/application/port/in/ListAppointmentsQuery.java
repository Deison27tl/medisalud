package com.ceiba.medisalud.application.port.in;

import java.time.LocalDateTime;
import java.util.UUID;

public record ListAppointmentsQuery(
        UUID doctorId,
        UUID patientId,
        String status,
        LocalDateTime from,
        LocalDateTime to
) {}
