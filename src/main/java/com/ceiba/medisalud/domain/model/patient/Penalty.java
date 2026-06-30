package com.ceiba.medisalud.domain.model.patient;

import java.time.LocalDateTime;
import java.util.Objects;

public class Penalty {

    private final LocalDateTime cancelledAt;

    public Penalty(LocalDateTime cancelledAt) {
        this.cancelledAt = Objects.requireNonNull(cancelledAt, "cancelledAt es obligatorio");
    }

    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }
}
