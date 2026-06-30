package com.ceiba.medisalud.domain.model.shared;

import com.ceiba.medisalud.domain.exception.InvalidValueException;

import java.util.Objects;

public final class PhoneNumber {

    private final String value;

    // nullable: telefono es opcional en Doctor
    public PhoneNumber(String value) {
        if (value != null) {
            String digits = value.replaceAll("[^0-9]", "");
            if (digits.length() < 7) {
                throw new InvalidValueException(
                        "El telefono debe contener al menos 7 digitos: " + value);
            }
        }
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public boolean isEmpty() {
        return value == null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PhoneNumber)) return false;
        return Objects.equals(value, ((PhoneNumber) o).value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value != null ? value : "";
    }
}
