package com.ceiba.medisalud.infrastructure.adapter.out.persistence;

import com.ceiba.medisalud.domain.model.patient.IdentityDocument;
import com.ceiba.medisalud.domain.model.patient.Patient;
import com.ceiba.medisalud.domain.model.patient.PatientId;
import com.ceiba.medisalud.domain.model.patient.Penalty;
import com.ceiba.medisalud.domain.model.shared.Email;
import com.ceiba.medisalud.domain.model.shared.FullName;
import com.ceiba.medisalud.domain.model.shared.PhoneNumber;

import java.util.List;

class PatientMapper {

    private PatientMapper() {}

    static Patient toDomain(PatientJpaEntity e) {
        List<Penalty> penalties = e.getPenalties().stream()
                .map(p -> new Penalty(p.getCancelledAt()))
                .toList();
        return Patient.reconstruct(
                PatientId.of(e.getId()),
                new FullName(e.getName()),
                new IdentityDocument(e.getDocument()),
                new PhoneNumber(e.getPhone()),
                new Email(e.getEmail()),
                e.getBirthDate(),
                penalties
        );
    }

    static PatientJpaEntity updateEntity(PatientJpaEntity entity, Patient p) {
        entity.setId(p.getId().getValue());
        entity.setName(p.getName().getValue());
        entity.setDocument(p.getDocument().getValue());
        entity.setPhone(p.getPhone() != null ? p.getPhone().getValue() : null);
        entity.setEmail(p.getEmail() != null ? p.getEmail().getValue() : null);
        entity.setBirthDate(p.getBirthDate());

        entity.getPenalties().clear();
        p.getPenalties().forEach(penalty -> {
            PenaltyJpaEntity pe = new PenaltyJpaEntity();
            pe.setPatient(entity);
            pe.setCancelledAt(penalty.getCancelledAt());
            entity.getPenalties().add(pe);
        });
        return entity;
    }
}
