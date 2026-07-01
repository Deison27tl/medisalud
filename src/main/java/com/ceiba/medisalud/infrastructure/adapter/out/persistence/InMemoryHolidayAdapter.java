package com.ceiba.medisalud.infrastructure.adapter.out.persistence;

import com.ceiba.medisalud.domain.port.out.HolidayPort;

import java.time.LocalDate;
import java.util.Set;

public class InMemoryHolidayAdapter implements HolidayPort {

    // Festivos colombianos 2026
    private static final Set<LocalDate> HOLIDAYS = Set.of(
            LocalDate.of(2026, 1, 1),   // Año Nuevo
            LocalDate.of(2026, 1, 12),  // Reyes Magos (transferido)
            LocalDate.of(2026, 3, 23),  // San José (transferido)
            LocalDate.of(2026, 4, 2),   // Jueves Santo
            LocalDate.of(2026, 4, 3),   // Viernes Santo
            LocalDate.of(2026, 5, 1),   // Día del Trabajo
            LocalDate.of(2026, 5, 18),  // Ascensión de Jesús (transferido)
            LocalDate.of(2026, 6, 8),   // Corpus Christi (transferido)
            LocalDate.of(2026, 6, 15),  // Sagrado Corazón (transferido)
            LocalDate.of(2026, 6, 29),  // San Pedro y San Pablo
            LocalDate.of(2026, 7, 20),  // Día de la Independencia
            LocalDate.of(2026, 8, 7),   // Batalla de Boyacá
            LocalDate.of(2026, 8, 17),  // Asunción de la Virgen (transferido)
            LocalDate.of(2026, 10, 12), // Día de la Raza (transferido)
            LocalDate.of(2026, 11, 2),  // Todos los Santos (transferido)
            LocalDate.of(2026, 11, 16), // Independencia de Cartagena (transferido)
            LocalDate.of(2026, 12, 8),  // Inmaculada Concepción
            LocalDate.of(2026, 12, 25)  // Navidad
    );

    @Override
    public boolean isHoliday(LocalDate date) {
        return HOLIDAYS.contains(date);
    }
}
