package com.ceiba.medisalud.infrastructure.adapter.out.time;

import com.ceiba.medisalud.domain.port.out.ClockPort;

import java.time.Instant;

public class SystemClockAdapter implements ClockPort {

    @Override
    public Instant now() {
        return Instant.now();
    }
}
