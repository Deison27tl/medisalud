package com.ceiba.medisalud.domain.model.appointment;

import com.ceiba.medisalud.domain.exception.InvalidSlotException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

class TimeSlotTest {

    // --- Franjas válidas ---

    @Test
    void debeAceptarLunes0800() {
        // Lunes 2026-06-29 08:00
        assertThatCode(() -> new TimeSlot(LocalDateTime.of(2026, 6, 29, 8, 0)))
                .doesNotThrowAnyException();
    }

    @Test
    void debeAceptarLunes0830() {
        assertThatCode(() -> new TimeSlot(LocalDateTime.of(2026, 6, 29, 8, 30)))
                .doesNotThrowAnyException();
    }

    @Test
    void debeAceptarViernes1730_ultimaFranjaValida() {
        // Viernes 2026-07-03 17:30
        assertThatCode(() -> new TimeSlot(LocalDateTime.of(2026, 7, 3, 17, 30)))
                .doesNotThrowAnyException();
    }

    @Test
    void debeAceptarSabado1230_ultimaFranjaValida() {
        // Sabado 2026-07-04 12:30
        assertThatCode(() -> new TimeSlot(LocalDateTime.of(2026, 7, 4, 12, 30)))
                .doesNotThrowAnyException();
    }

    // --- Franjas inválidas ---

    @Test
    void debeRechazarViernes1800_fueraDeHorario() {
        assertThatThrownBy(() -> new TimeSlot(LocalDateTime.of(2026, 7, 3, 18, 0)))
                .isInstanceOf(InvalidSlotException.class);
    }

    @Test
    void debeRechazarFranjaExactamenteA18h00ElViernes() {
        // límite exacto: 18:00 NO es franja válida (la última válida es 17:30)
        LocalDateTime viernesA18 = LocalDateTime.of(2026, 7, 3, 18, 0);
        assertThatThrownBy(() -> new TimeSlot(viernesA18))
                .isInstanceOf(InvalidSlotException.class);
    }

    @Test
    void debeRechazarLunes0730_antesDeHorario() {
        assertThatThrownBy(() -> new TimeSlot(LocalDateTime.of(2026, 6, 29, 7, 30)))
                .isInstanceOf(InvalidSlotException.class);
    }

    @Test
    void debeRechazarFranjaNoAlineadaA30min() {
        assertThatThrownBy(() -> new TimeSlot(LocalDateTime.of(2026, 6, 29, 8, 15)))
                .isInstanceOf(InvalidSlotException.class);
    }

    @Test
    void debeRechazarSabado1300_fueraDeHorario() {
        assertThatThrownBy(() -> new TimeSlot(LocalDateTime.of(2026, 7, 4, 13, 0)))
                .isInstanceOf(InvalidSlotException.class);
    }

    @Test
    void debeRechazarDomingo() {
        // Domingo 2026-07-05
        assertThatThrownBy(() -> new TimeSlot(LocalDateTime.of(2026, 7, 5, 9, 0)))
                .isInstanceOf(InvalidSlotException.class)
                .hasMessageContaining("domingo");
    }

    @Test
    void debeRechazarFranjaConSegundos() {
        assertThatThrownBy(() -> new TimeSlot(LocalDateTime.of(2026, 6, 29, 8, 0, 1)))
                .isInstanceOf(InvalidSlotException.class);
    }

    // --- isOnSameSlot ---

    @Test
    void isOnSameSlotTrueParaMismaFechaHora() {
        TimeSlot a = new TimeSlot(LocalDateTime.of(2026, 6, 29, 9, 0));
        TimeSlot b = new TimeSlot(LocalDateTime.of(2026, 6, 29, 9, 0));
        assertThat(a.isOnSameSlot(b)).isTrue();
    }

    @Test
    void isOnSameSlotFalseParaFechasDistintas() {
        TimeSlot a = new TimeSlot(LocalDateTime.of(2026, 6, 29, 9, 0));
        TimeSlot b = new TimeSlot(LocalDateTime.of(2026, 6, 30, 9, 0));
        assertThat(a.isOnSameSlot(b)).isFalse();
    }

    @Test
    void isOnSameSlotFalseParaHorasDistintas() {
        TimeSlot a = new TimeSlot(LocalDateTime.of(2026, 6, 29, 9, 0));
        TimeSlot b = new TimeSlot(LocalDateTime.of(2026, 6, 29, 9, 30));
        assertThat(a.isOnSameSlot(b)).isFalse();
    }
}
