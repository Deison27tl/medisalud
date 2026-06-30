package com.ceiba.medisalud.domain.model.patient;

import com.ceiba.medisalud.domain.exception.InvalidValueException;

import java.util.Objects;

public final class IdentityDocument {

    private final String value;

    public IdentityDocument(String value) {
        if (value == null || value.isBlank()) {
            throw new InvalidValueException("El documento de identidad es obligatorio");
        }
        if (value.trim().length() < 7) {
            throw new InvalidValueException(
                    "El documento de identidad debe tener al menos 7 caracteres");
        }
        this.value = value.trim();
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof IdentityDocument)) return false;
        return value.equals(((IdentityDocument) o).value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
