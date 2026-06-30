package com.ceiba.medisalud.domain.model.doctor;

import java.util.Objects;
import java.util.UUID;

public final class DoctorId {

    private final UUID value;

    private DoctorId(UUID value) {
        this.value = Objects.requireNonNull(value, "DoctorId no puede ser null");
    }

    public static DoctorId of(UUID value) {
        return new DoctorId(value);
    }

    public static DoctorId generate() {
        return new DoctorId(UUID.randomUUID());
    }

    public UUID getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DoctorId)) return false;
        return value.equals(((DoctorId) o).value);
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
