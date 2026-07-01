package com.ceiba.medisalud.domain.model.appointment;

import com.ceiba.medisalud.domain.exception.InvalidStateTransitionException;
import com.ceiba.medisalud.domain.model.doctor.DoctorId;
import com.ceiba.medisalud.domain.model.patient.PatientId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

class AppointmentTest {

    // Franja: Lunes 2026-06-29 10:00 UTC
    private static final LocalDateTime SLOT_DT = LocalDateTime.of(2026, 6, 29, 10, 0);
    private static final Instant SLOT_INSTANT = Instant.parse("2026-06-29T10:00:00Z");

    private Appointment buildAppointment() {
        return new Appointment(
                AppointmentId.generate(),
                PatientId.generate(),
                DoctorId.generate(),
                new TimeSlot(SLOT_DT)
        );
    }

    // --- isActive ---

    @Test
    void isActiveTrueParaProgramada() {
        Appointment apt = buildAppointment();
        assertThat(apt.isActive()).isTrue();
    }

    @Test
    void isActiveTrueParaAtendida() {
        Appointment apt = buildAppointment();
        apt.markAsAttended();
        assertThat(apt.isActive()).isTrue();
    }

    @Test
    void isActiveFalseParaCancelada() {
        Appointment apt = buildAppointment();
        apt.cancel(Instant.now());
        assertThat(apt.isActive()).isFalse();
    }

    // --- isLateCancellation (límite exacto: < 2h es tardía) ---

    @Test
    void isLateCancellationTrueCuandoNowEstaA1h59minDelSlot() {
        // slot - 1h59min = 08:01
        Instant now = SLOT_INSTANT.minusSeconds(60 * 60 + 59 * 60); // 1h59min antes
        Appointment apt = buildAppointment();
        assertThat(apt.isLateCancellation(now)).isTrue();
    }

    @Test
    void isLateCancellationFalseCuandoNowEstaA2h01minDelSlot() {
        // slot - 2h01min = 07:59
        Instant now = SLOT_INSTANT.minusSeconds(2 * 60 * 60 + 60); // 2h01min antes
        Appointment apt = buildAppointment();
        assertThat(apt.isLateCancellation(now)).isFalse();
    }

    @Test
    void isLateCancellationFalseCuandoNowEstaExactamenteA2hDelSlot() {
        // Exactamente 2h antes → NO es tardía (límite NO inclusivo por la izquierda)
        Instant now = SLOT_INSTANT.minusSeconds(2 * 60 * 60);
        Appointment apt = buildAppointment();
        assertThat(apt.isLateCancellation(now)).isFalse();
    }

    // --- cancel ---

    @Test
    void cancelCambiaStatusACanceladaYRegistraCancelledAt() {
        Appointment apt = buildAppointment();
        Instant now = Instant.parse("2026-06-29T08:00:00Z");
        apt.cancel(now);
        assertThat(apt.getStatus()).isEqualTo(AppointmentStatus.CANCELADA);
        assertThat(apt.getCancelledAt()).isNotNull();
    }

    // --- markAsAttended ---

    @Test
    void markAsAttendedCambiaStatusAAtendida() {
        Appointment apt = buildAppointment();
        apt.markAsAttended();
        assertThat(apt.getStatus()).isEqualTo(AppointmentStatus.ATENDIDA);
    }

    @Test
    void markAsAttendedEnCitaCanceladaLanzaExcepcion() {
        Appointment apt = buildAppointment();
        apt.cancel(Instant.now());
        assertThatThrownBy(apt::markAsAttended)
                .isInstanceOf(InvalidStateTransitionException.class);
    }

    // --- guardas de transición de estado en cancel ---

    @Test
    void cancelar_citaYaCancelada_debeLanzarExcepcion() {
        Appointment apt = buildAppointment();
        Instant now = Instant.parse("2026-06-29T08:00:00Z");
        apt.cancel(now);
        assertThatThrownBy(() -> apt.cancel(now))
                .isInstanceOf(InvalidStateTransitionException.class);
    }

    @Test
    void cancelar_citaAtendida_debeLanzarExcepcion() {
        Appointment apt = buildAppointment();
        Instant now = Instant.parse("2026-06-29T08:00:00Z");
        apt.markAsAttended();
        assertThatThrownBy(() -> apt.cancel(now))
                .isInstanceOf(InvalidStateTransitionException.class);
    }

    @Test
    void estadoInicialEsProgramada() {
        Appointment apt = buildAppointment();
        assertThat(apt.getStatus()).isEqualTo(AppointmentStatus.PROGRAMADA);
    }
}
