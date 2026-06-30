package com.ceiba.medisalud.domain.exception;

public class AppointmentNotFoundException extends DomainException {
    public AppointmentNotFoundException(String id) {
        super("Cita no encontrada con id: " + id);
    }
}
