package com.ceiba.medisalud.domain.model.appointment;

import com.ceiba.medisalud.domain.exception.InvalidSlotException;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;

public final class TimeSlot {

    private static final LocalTime WORKDAY_START = LocalTime.of(8, 0);
    private static final LocalTime WORKDAY_END   = LocalTime.of(18, 0);
    private static final LocalTime SATURDAY_END  = LocalTime.of(13, 0);

    private final LocalDateTime value;

    public TimeSlot(LocalDateTime value) {
        Objects.requireNonNull(value, "La fecha/hora de la franja es obligatoria");

        DayOfWeek day = value.getDayOfWeek();

        if (day == DayOfWeek.SUNDAY) {
            throw new InvalidSlotException("No hay atencion los domingos");
        }

        int minute = value.getMinute();
        if (minute != 0 && minute != 30) {
            throw new InvalidSlotException(
                    "La franja debe estar alineada a intervalos de 30 minutos (xx:00 o xx:30)");
        }

        if (value.getSecond() != 0 || value.getNano() != 0) {
            throw new InvalidSlotException(
                    "La franja no debe tener segundos ni nanosegundos");
        }

        LocalTime time = value.toLocalTime();

        if (day == DayOfWeek.SATURDAY) {
            if (time.isBefore(WORKDAY_START) || !time.isBefore(SATURDAY_END)) {
                throw new InvalidSlotException(
                        "Los sabados la atencion es de 08:00 a 12:30 (ultima franja)");
            }
        } else {
            // Lunes a Viernes
            if (time.isBefore(WORKDAY_START) || !time.isBefore(WORKDAY_END)) {
                throw new InvalidSlotException(
                        "De lunes a viernes la atencion es de 08:00 a 17:30 (ultima franja)");
            }
        }

        this.value = value;
    }

    public LocalDateTime getValue() {
        return value;
    }

    public boolean isOnSameSlot(TimeSlot other) {
        return this.value.equals(other.value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TimeSlot)) return false;
        return value.equals(((TimeSlot) o).value);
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
