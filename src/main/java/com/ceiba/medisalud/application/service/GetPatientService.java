package com.ceiba.medisalud.application.service;

import com.ceiba.medisalud.application.port.in.GetPatientUseCase;
import com.ceiba.medisalud.domain.exception.PatientNotFoundException;
import com.ceiba.medisalud.domain.model.patient.Patient;
import com.ceiba.medisalud.domain.model.patient.PatientId;
import com.ceiba.medisalud.domain.port.out.PatientRepositoryPort;

import java.util.UUID;

public class GetPatientService implements GetPatientUseCase {

    private final PatientRepositoryPort patientRepository;

    public GetPatientService(PatientRepositoryPort patientRepository) {
        this.patientRepository = patientRepository;
    }

    @Override
    public Patient getById(UUID id) {
        return patientRepository.findById(PatientId.of(id))
                .orElseThrow(() -> new PatientNotFoundException("Paciente no encontrado: " + id));
    }
}
