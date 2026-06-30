package com.ceiba.medisalud.domain.model.shared;

import com.ceiba.medisalud.domain.exception.InvalidValueException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class FullNameTest {

    @Test
    void debeCrearseConNombreValido() {
        assertThatCode(() -> new FullName("Ana")).doesNotThrowAnyException();
        assertThatCode(() -> new FullName("Maria Gonzalez")).doesNotThrowAnyException();
        assertThatCode(() -> new FullName("A".repeat(100))).doesNotThrowAnyException();
    }

    @Test
    void debeCrearseConExactamenteTresCaracteres() {
        FullName fn = new FullName("Ana");
        assertThat(fn.getValue()).isEqualTo("Ana");
    }

    @Test
    void debeRechazarNombreNull() {
        assertThatThrownBy(() -> new FullName(null))
                .isInstanceOf(InvalidValueException.class);
    }

    @Test
    void debeRechazarNombreVacio() {
        assertThatThrownBy(() -> new FullName("   "))
                .isInstanceOf(InvalidValueException.class);
    }

    @Test
    void debeRechazarNombreConMenosDeTresCaracteres() {
        assertThatThrownBy(() -> new FullName("AB"))
                .isInstanceOf(InvalidValueException.class);
    }

    @Test
    void debeRechazarNombreConMasDeNoventa_YNueveCaracteres() {
        assertThatThrownBy(() -> new FullName("A".repeat(101)))
                .isInstanceOf(InvalidValueException.class);
    }

    @Test
    void debeRecortarEspaciosEnExtremos() {
        FullName fn = new FullName("  Juan  ");
        assertThat(fn.getValue()).isEqualTo("Juan");
    }

    @Test
    void equalsBasadoEnValor() {
        assertThat(new FullName("Juan")).isEqualTo(new FullName("Juan"));
        assertThat(new FullName("Juan")).isNotEqualTo(new FullName("Pedro"));
    }
}
