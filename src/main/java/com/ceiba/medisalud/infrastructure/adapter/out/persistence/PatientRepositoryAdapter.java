package com.ceiba.medisalud.infrastructure.adapter.out.persistence;

import com.ceiba.medisalud.domain.model.patient.Patient;
import com.ceiba.medisalud.domain.model.patient.PatientId;
import com.ceiba.medisalud.domain.port.out.PatientRepositoryPort;

import java.util.Optional;

public class PatientRepositoryAdapter implements PatientRepositoryPort {

    private final PatientJpaRepository jpa;

    public PatientRepositoryAdapter(PatientJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Patient save(Patient patient) {
        // Load-then-update prevents phantom duplicates with orphan-removal on penalties
        PatientJpaEntity entity = jpa.findById(patient.getId().getValue())
                .orElseGet(PatientJpaEntity::new);
        PatientMapper.updateEntity(entity, patient);
        return PatientMapper.toDomain(jpa.save(entity));
    }

    @Override
    public Optional<Patient> findById(PatientId id) {
        return jpa.findById(id.getValue()).map(PatientMapper::toDomain);
    }

    @Override
    public boolean existsByDocument(String document) {
        return jpa.existsByDocument(document);
    }
}
