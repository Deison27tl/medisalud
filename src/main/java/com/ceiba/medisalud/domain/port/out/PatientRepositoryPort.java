package com.ceiba.medisalud.domain.port.out;

import com.ceiba.medisalud.domain.model.patient.Patient;
import com.ceiba.medisalud.domain.model.patient.PatientId;

import java.util.Optional;

public interface PatientRepositoryPort {
    Patient save(Patient patient);
    Optional<Patient> findById(PatientId id);
    boolean existsByDocument(String document);
}
