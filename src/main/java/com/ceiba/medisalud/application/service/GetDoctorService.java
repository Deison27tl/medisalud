package com.ceiba.medisalud.application.service;

import com.ceiba.medisalud.application.port.in.GetDoctorUseCase;
import com.ceiba.medisalud.domain.exception.DoctorNotFoundException;
import com.ceiba.medisalud.domain.model.doctor.Doctor;
import com.ceiba.medisalud.domain.model.doctor.DoctorId;
import com.ceiba.medisalud.domain.port.out.DoctorRepositoryPort;

import java.util.UUID;

public class GetDoctorService implements GetDoctorUseCase {

    private final DoctorRepositoryPort doctorRepository;

    public GetDoctorService(DoctorRepositoryPort doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    @Override
    public Doctor getById(UUID id) {
        return doctorRepository.findById(DoctorId.of(id))
                .orElseThrow(() -> new DoctorNotFoundException("Médico no encontrado: " + id));
    }
}
