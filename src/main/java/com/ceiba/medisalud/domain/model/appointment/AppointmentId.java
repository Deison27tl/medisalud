package com.ceiba.medisalud.domain.model.appointment;

import java.util.Objects;
import java.util.UUID;

public final class AppointmentId {

    private final UUID value;

    private AppointmentId(UUID value) {
        this.value = Objects.requireNonNull(value, "AppointmentId no puede ser null");
    }

    public static AppointmentId of(UUID value) {
        return new AppointmentId(value);
    }

    public static AppointmentId generate() {
        return new AppointmentId(UUID.randomUUID());
    }

    public UUID getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AppointmentId)) return false;
        return value.equals(((AppointmentId) o).value);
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
