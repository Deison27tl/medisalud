package com.ceiba.medisalud.infrastructure.adapter.in.rest.dto;

import com.ceiba.medisalud.domain.model.appointment.TimeSlot;

import java.time.LocalDateTime;

public record AvailableSlotResponse(LocalDateTime dateTime) {

    public static AvailableSlotResponse from(TimeSlot slot) {
        return new AvailableSlotResponse(slot.getValue());
    }
}
