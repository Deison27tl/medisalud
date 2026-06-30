package com.ceiba.medisalud.domain.port.out;

import java.time.Instant;

public interface ClockPort {
    Instant now();
}
