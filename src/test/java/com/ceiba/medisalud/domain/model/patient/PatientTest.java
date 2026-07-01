package com.ceiba.medisalud.domain.model.patient;

import com.ceiba.medisalud.domain.exception.InvalidValueException;
import com.ceiba.medisalud.domain.model.shared.Email;
import com.ceiba.medisalud.domain.model.shared.FullName;
import com.ceiba.medisalud.domain.model.shared.PhoneNumber;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.*;

class PatientTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 6, 30);

    private Patient buildPatientWithPenalties(Instant... cancelledAts) {
        Patient patient = buildPatient(null);
        for (Instant instant : cancelledAts) {
            patient.registerPenalty(LocalDateTime.ofInstant(instant, ZoneOffset.UTC));
        }
        return patient;
    }

    private Patient buildPatient(LocalDate birthDate) {
        return new Patient(
                PatientId.generate(),
                new FullName("Carlos Ruiz"),
                new IdentityDocument("1234567"),
                new PhoneNumber("3001234567"),
                new Email("carlos@test.com"),
                birthDate,
                TODAY
        );
    }

    @Test
    void debeCrearseConBirthDateNull() {
        assertThatCode(() -> buildPatient(null)).doesNotThrowAnyException();
    }

    @Test
    void debeCrearseConBirthDatePasada() {
        assertThatCode(() -> buildPatient(LocalDate.of(1990, 5, 15)))
                .doesNotThrowAnyException();
    }

    @Test
    void debeRechazarBirthDateFutura() {
        assertThatThrownBy(() -> buildPatient(TODAY.plusDays(1)))
                .isInstanceOf(InvalidValueException.class)
                .hasMessageContaining("futura");
    }

    @Test
    void debeRechazarBirthDateIgualAHoy() {
        // La fecha de hoy no es futura, debe aceptarse
        assertThatCode(() -> buildPatient(TODAY)).doesNotThrowAnyException();
    }

    @Test
    void registerPenaltyAgregaUnaPenalizacion() {
        Patient patient = buildPatient(null);
        patient.registerPenalty(LocalDateTime.now(ZoneOffset.UTC));
        assertThat(patient.getPenalties()).hasSize(1);
    }

    @Test
    void countRecentPenaltiesCuentaCorrectamenteDentroDeVentana() {
        Patient patient = buildPatient(null);
        Instant now = Instant.parse("2026-06-30T12:00:00Z");

        // dentro de ventana (hace 1 día)
        patient.registerPenalty(LocalDateTime.ofInstant(now.minusSeconds(86400), ZoneOffset.UTC));
        // dentro de ventana (hace 29 días)
        patient.registerPenalty(LocalDateTime.ofInstant(now.minusSeconds(86400L * 29), ZoneOffset.UTC));
        // fuera de ventana (hace 31 días)
        patient.registerPenalty(LocalDateTime.ofInstant(now.minusSeconds(86400L * 31), ZoneOffset.UTC));

        assertThat(patient.countRecentPenalties(now, 30)).isEqualTo(2);
    }

    @Test
    void isBlocedTrueConTresPenalizacionesEnUltimos30Dias() {
        Patient patient = buildPatient(null);
        Instant now = Instant.parse("2026-06-30T12:00:00Z");

        for (int i = 0; i < 3; i++) {
            patient.registerPenalty(
                    LocalDateTime.ofInstant(now.minusSeconds(86400L * i), ZoneOffset.UTC));
        }

        assertThat(patient.isBlocked(now)).isTrue();
    }

    @Test
    void isBlockedFalseConDosPenalizacionesEnUltimos30Dias() {
        Patient patient = buildPatient(null);
        Instant now = Instant.parse("2026-06-30T12:00:00Z");

        for (int i = 0; i < 2; i++) {
            patient.registerPenalty(
                    LocalDateTime.ofInstant(now.minusSeconds(86400L * i), ZoneOffset.UTC));
        }

        assertThat(patient.isBlocked(now)).isFalse();
    }

    @Test
    void isBlockedFalseConTresPenalizacionesPeroUnaFueraDeVentana() {
        Patient patient = buildPatient(null);
        Instant now = Instant.parse("2026-06-30T12:00:00Z");

        // 2 dentro de ventana
        patient.registerPenalty(LocalDateTime.ofInstant(now.minusSeconds(86400L), ZoneOffset.UTC));
        patient.registerPenalty(LocalDateTime.ofInstant(now.minusSeconds(86400L * 2), ZoneOffset.UTC));
        // 1 fuera de ventana
        patient.registerPenalty(LocalDateTime.ofInstant(now.minusSeconds(86400L * 31), ZoneOffset.UTC));

        assertThat(patient.isBlocked(now)).isFalse();
    }

    @Test
    void pacienteConPenalizacionDe29Dias_noDebeEstarBloqueado() {
        Instant now = Instant.parse("2026-06-30T10:00:00Z");
        // hace 31 días queda fuera de la ventana → solo 2 penalizaciones válidas → NO bloqueado
        Patient patient = buildPatientWithPenalties(
                now.minus(31, ChronoUnit.DAYS),
                now.minus(10, ChronoUnit.DAYS),
                now.minus(5,  ChronoUnit.DAYS));
        assertThat(patient.isBlocked(now)).isFalse();
    }

    @Test
    void pacienteConTresPenalizacionesDentroDeVentana_debeEstarBloqueado() {
        Instant now = Instant.parse("2026-06-30T10:00:00Z");
        // las 3 están dentro de los 30 días → bloqueado
        Patient patient = buildPatientWithPenalties(
                now.minus(29, ChronoUnit.DAYS),
                now.minus(10, ChronoUnit.DAYS),
                now.minus(5,  ChronoUnit.DAYS));
        assertThat(patient.isBlocked(now)).isTrue();
    }

    @Test
    void penaltiesEsInmutableDesdeExterior() {
        Patient patient = buildPatient(null);
        assertThatThrownBy(() -> patient.getPenalties().add(new Penalty(LocalDateTime.now())))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
