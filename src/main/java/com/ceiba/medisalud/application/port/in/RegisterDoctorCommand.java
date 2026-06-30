package com.ceiba.medisalud.application.port.in;

public record RegisterDoctorCommand(
        String name,
        String specialty,
        String phone,
        String email
) {}
