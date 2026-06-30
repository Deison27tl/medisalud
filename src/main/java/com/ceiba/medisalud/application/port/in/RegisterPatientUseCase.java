package com.ceiba.medisalud.application.port.in;

import com.ceiba.medisalud.domain.model.patient.Patient;

public interface RegisterPatientUseCase {
    Patient register(RegisterPatientCommand command);
}
