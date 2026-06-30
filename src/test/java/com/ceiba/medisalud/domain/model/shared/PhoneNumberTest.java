package com.ceiba.medisalud.domain.model.shared;

import com.ceiba.medisalud.domain.exception.InvalidValueException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class PhoneNumberTest {

    @Test
    void debeAceptarPhoneNull() {
        assertThatCode(() -> new PhoneNumber(null)).doesNotThrowAnyException();
        assertThat(new PhoneNumber(null).isEmpty()).isTrue();
    }

    @Test
    void debeAceptarTelefonoConSietedigitos() {
        assertThatCode(() -> new PhoneNumber("5551001")).doesNotThrowAnyException();
    }

    @Test
    void debeAceptarTelefonoConGuiones() {
        assertThatCode(() -> new PhoneNumber("555-1001")).doesNotThrowAnyException();
    }

    @Test
    void debeAceptarTelefonoConMasDeSetentaDigitos() {
        assertThatCode(() -> new PhoneNumber("3001234567")).doesNotThrowAnyException();
    }

    @Test
    void debeRechazarTelefonoConMenosDeSieteDigitos() {
        assertThatThrownBy(() -> new PhoneNumber("123456"))
                .isInstanceOf(InvalidValueException.class);
    }

    @Test
    void debeRechazarTelefonoSoloConGuiones() {
        assertThatThrownBy(() -> new PhoneNumber("------"))
                .isInstanceOf(InvalidValueException.class);
    }
}
