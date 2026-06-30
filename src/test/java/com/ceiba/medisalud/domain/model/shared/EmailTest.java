package com.ceiba.medisalud.domain.model.shared;

import com.ceiba.medisalud.domain.exception.InvalidValueException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class EmailTest {

    @Test
    void debeAceptarEmailNull() {
        assertThatCode(() -> new Email(null)).doesNotThrowAnyException();
        assertThat(new Email(null).isEmpty()).isTrue();
    }

    @Test
    void debeAceptarEmailValido() {
        assertThatCode(() -> new Email("maria@medisalud.com")).doesNotThrowAnyException();
        assertThat(new Email("maria@medisalud.com").getValue()).isEqualTo("maria@medisalud.com");
    }

    @Test
    void debeRechazarEmailSinArroba() {
        assertThatThrownBy(() -> new Email("mariasindomain"))
                .isInstanceOf(InvalidValueException.class);
    }

    @Test
    void debeRechazarEmailSinDominio() {
        assertThatThrownBy(() -> new Email("maria@"))
                .isInstanceOf(InvalidValueException.class);
    }

    @Test
    void debeRechazarEmailSinExtension() {
        assertThatThrownBy(() -> new Email("maria@dominio"))
                .isInstanceOf(InvalidValueException.class);
    }

    @Test
    void equalsBasadoEnValor() {
        assertThat(new Email("a@b.com")).isEqualTo(new Email("a@b.com"));
        assertThat(new Email(null)).isEqualTo(new Email(null));
    }
}
