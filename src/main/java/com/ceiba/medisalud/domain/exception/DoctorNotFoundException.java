package com.ceiba.medisalud.domain.exception;

public class DoctorNotFoundException extends DomainException {
    public DoctorNotFoundException(String id) {
        super("Medico no encontrado con id: " + id);
    }
}
