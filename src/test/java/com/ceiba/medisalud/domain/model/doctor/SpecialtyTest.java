package com.ceiba.medisalud.domain.model.doctor;

import com.ceiba.medisalud.domain.exception.InvalidValueException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class SpecialtyTest {

    @Test
    void debeCrearseConEspecialidadValida() {
        assertThatCode(() -> new Specialty("Cardiologia")).doesNotThrowAnyException();
        assertThat(new Specialty("Cardiologia").getValue()).isEqualTo("Cardiologia");
    }

    @Test
    void debeAceptarTextoLargo() {
        assertThatCode(() -> new Specialty("A".repeat(100))).doesNotThrowAnyException();
    }

    @Test
    void debeRechazarNull() {
        assertThatThrownBy(() -> new Specialty(null))
                .isInstanceOf(InvalidValueException.class);
    }

    @Test
    void debeRechazarBlank() {
        assertThatThrownBy(() -> new Specialty("   "))
                .isInstanceOf(InvalidValueException.class);
    }

    @Test
    void debeRechazarMasDeCienCaracteres() {
        assertThatThrownBy(() -> new Specialty("A".repeat(101)))
                .isInstanceOf(InvalidValueException.class);
    }

    @Test
    void equalsBasadoEnValor() {
        assertThat(new Specialty("Pediatria")).isEqualTo(new Specialty("Pediatria"));
        assertThat(new Specialty("Pediatria")).isNotEqualTo(new Specialty("Cardiologia"));
    }
}
