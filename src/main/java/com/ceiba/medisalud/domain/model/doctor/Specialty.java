package com.ceiba.medisalud.domain.model.doctor;

import com.ceiba.medisalud.domain.exception.InvalidValueException;

import java.util.Objects;

public final class Specialty {

    private final String value;

    public Specialty(String value) {
        if (value == null || value.isBlank()) {
            throw new InvalidValueException("La especialidad es obligatoria");
        }
        if (value.trim().length() > 100) {
            throw new InvalidValueException("La especialidad no puede superar 100 caracteres");
        }
        this.value = value.trim();
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Specialty)) return false;
        return value.equals(((Specialty) o).value);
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
