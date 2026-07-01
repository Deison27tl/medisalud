package com.ceiba.medisalud.application.port.in;

import com.ceiba.medisalud.domain.model.patient.Patient;

import java.util.UUID;

public interface GetPatientUseCase {
    Patient getById(UUID id);
}
