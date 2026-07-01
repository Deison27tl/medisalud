package com.ceiba.medisalud.domain.model.appointment;

import com.ceiba.medisalud.domain.exception.InvalidStateTransitionException;
import com.ceiba.medisalud.domain.model.doctor.DoctorId;
import com.ceiba.medisalud.domain.model.patient.PatientId;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Objects;

public class Appointment {

    private static final Duration LATE_CANCELLATION_THRESHOLD = Duration.ofHours(2);

    private final AppointmentId id;
    private final PatientId patientId;
    private final DoctorId doctorId;
    private final TimeSlot slot;
    private AppointmentStatus status;
    private LocalDateTime cancelledAt;

    public Appointment(AppointmentId id, PatientId patientId, DoctorId doctorId, TimeSlot slot) {
        this.id = Objects.requireNonNull(id, "id es obligatorio");
        this.patientId = Objects.requireNonNull(patientId, "patientId es obligatorio");
        this.doctorId = Objects.requireNonNull(doctorId, "doctorId es obligatorio");
        this.slot = Objects.requireNonNull(slot, "slot es obligatorio");
        this.status = AppointmentStatus.PROGRAMADA;
        this.cancelledAt = null;
    }

    /**
     * Retorna true si la cancelacion ocurre con menos de 2 horas de antelacion.
     * Debe llamarse ANTES de cancelar.
     */
    public boolean isLateCancellation(Instant now) {
        Instant slotInstant = slot.getValue().toInstant(ZoneOffset.UTC);
        Duration timeUntilSlot = Duration.between(now, slotInstant);
        // < 2h de antelacion → tardía; exactamente 2h → NO es tardía
        return timeUntilSlot.compareTo(LATE_CANCELLATION_THRESHOLD) < 0;
    }

    public void cancel(Instant now) {
        if (this.status != AppointmentStatus.PROGRAMADA) {
            throw new InvalidStateTransitionException(
                    "Solo se puede cancelar una cita en estado PROGRAMADA. Estado actual: " + this.status);
        }
        this.status = AppointmentStatus.CANCELADA;
        this.cancelledAt = LocalDateTime.ofInstant(now, ZoneOffset.UTC);
    }

    public void markAsAttended() {
        if (this.status != AppointmentStatus.PROGRAMADA) {
            throw new InvalidStateTransitionException(
                    "Solo se puede marcar como atendida una cita en estado PROGRAMADA. Estado actual: " + this.status);
        }
        this.status = AppointmentStatus.ATENDIDA;
    }

    public boolean isActive() {
        return status == AppointmentStatus.PROGRAMADA
                || status == AppointmentStatus.ATENDIDA;
    }

    public static Appointment reconstruct(
            AppointmentId id, PatientId patientId, DoctorId doctorId,
            TimeSlot slot, AppointmentStatus status, LocalDateTime cancelledAt) {
        Appointment apt = new Appointment(id, patientId, doctorId, slot);
        apt.status = status;
        apt.cancelledAt = cancelledAt;
        return apt;
    }

    public AppointmentId getId() { return id; }
    public PatientId getPatientId() { return patientId; }
    public DoctorId getDoctorId() { return doctorId; }
    public TimeSlot getSlot() { return slot; }
    public AppointmentStatus getStatus() { return status; }
    public LocalDateTime getCancelledAt() { return cancelledAt; }
}
