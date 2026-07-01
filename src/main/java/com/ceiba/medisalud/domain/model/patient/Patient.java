package com.ceiba.medisalud.domain.model.patient;

import com.ceiba.medisalud.domain.exception.InvalidValueException;
import com.ceiba.medisalud.domain.model.shared.Email;
import com.ceiba.medisalud.domain.model.shared.FullName;
import com.ceiba.medisalud.domain.model.shared.PhoneNumber;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Patient {

    private final PatientId id;
    private final FullName name;
    private final IdentityDocument document;
    private final PhoneNumber phone;
    private final Email email;
    private final LocalDate birthDate;
    private final List<Penalty> penalties;

    /**
     * @param today fecha actual inyectada (para determinismo en tests, RN-03)
     */
    public Patient(PatientId id, FullName name, IdentityDocument document,
                   PhoneNumber phone, Email email, LocalDate birthDate, LocalDate today) {
        this.id = Objects.requireNonNull(id, "id es obligatorio");
        this.name = Objects.requireNonNull(name, "nombre es obligatorio");
        this.document = Objects.requireNonNull(document, "documento es obligatorio");
        this.phone = Objects.requireNonNull(phone, "telefono es obligatorio");
        this.email = Objects.requireNonNull(email, "email es obligatorio");

        // RN-03: si se provee birthDate, no puede ser futura
        if (birthDate != null && birthDate.isAfter(today)) {
            throw new InvalidValueException(
                    "La fecha de nacimiento no puede ser una fecha futura");
        }
        this.birthDate = birthDate;
        this.penalties = new ArrayList<>();
    }

    public void registerPenalty(LocalDateTime cancelledAt) {
        penalties.add(new Penalty(cancelledAt));
    }

    public long countRecentPenalties(Instant now, int windowDays) {
        Instant windowStart = now.atOffset(ZoneOffset.UTC)
                .minusDays(windowDays)
                .toInstant();
        return penalties.stream()
                .map(p -> p.getCancelledAt().toInstant(ZoneOffset.UTC))
                .filter(cancelledAt -> !cancelledAt.isBefore(windowStart))
                .count();
    }

    public boolean isBlocked(Instant now) {
        return countRecentPenalties(now, 30) >= 3;
    }

    public static Patient reconstruct(PatientId id, FullName name, IdentityDocument document,
                                       PhoneNumber phone, Email email, LocalDate birthDate,
                                       List<Penalty> existingPenalties) {
        // LocalDate.MAX bypasses the future-date guard during DB rehydration
        Patient p = new Patient(id, name, document, phone, email, birthDate, LocalDate.MAX);
        p.penalties.addAll(existingPenalties);
        return p;
    }

    public PatientId getId() { return id; }
    public FullName getName() { return name; }
    public IdentityDocument getDocument() { return document; }
    public PhoneNumber getPhone() { return phone; }
    public Email getEmail() { return email; }
    public LocalDate getBirthDate() { return birthDate; }
    public List<Penalty> getPenalties() { return Collections.unmodifiableList(penalties); }
}
