package com.ceiba.medisalud.domain.model.shared;

import com.ceiba.medisalud.domain.exception.InvalidValueException;

import java.util.Objects;

public final class FullName {

    private final String value;

    public FullName(String value) {
        if (value == null || value.isBlank()) {
            throw new InvalidValueException("El nombre completo es obligatorio");
        }
        if (value.trim().length() < 3) {
            throw new InvalidValueException("El nombre completo debe tener al menos 3 caracteres");
        }
        if (value.trim().length() > 100) {
            throw new InvalidValueException("El nombre completo no puede superar 100 caracteres");
        }
        this.value = value.trim();
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FullName)) return false;
        return value.equals(((FullName) o).value);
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
