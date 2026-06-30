package com.ceiba.medisalud.application.port.in;

import java.time.LocalDate;

public record RegisterPatientCommand(
        String name,
        String document,
        String phone,
        String email,
        LocalDate birthDate
) {}
