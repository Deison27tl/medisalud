package com.ceiba.medisalud.application.port.in;

import com.ceiba.medisalud.domain.model.doctor.Doctor;

import java.util.UUID;

public interface GetDoctorUseCase {
    Doctor getById(UUID id);
}
