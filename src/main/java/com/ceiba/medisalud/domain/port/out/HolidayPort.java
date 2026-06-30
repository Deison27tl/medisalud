package com.ceiba.medisalud.domain.port.out;

import java.time.LocalDate;

public interface HolidayPort {
    boolean isHoliday(LocalDate date);
}
