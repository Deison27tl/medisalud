package com.ceiba.medisalud.domain.model.patient;

import java.util.Objects;
import java.util.UUID;

public final class PatientId {

    private final UUID value;

    private PatientId(UUID value) {
        this.value = Objects.requireNonNull(value, "PatientId no puede ser null");
    }

    public static PatientId of(UUID value) {
        return new PatientId(value);
    }

    public static PatientId generate() {
        return new PatientId(UUID.randomUUID());
    }

    public UUID getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PatientId)) return false;
        return value.equals(((PatientId) o).value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
