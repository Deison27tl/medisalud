package com.ceiba.medisalud.domain.port.out;

import com.ceiba.medisalud.domain.model.doctor.Doctor;
import com.ceiba.medisalud.domain.model.doctor.DoctorId;

import java.util.List;
import java.util.Optional;

public interface DoctorRepositoryPort {
    Doctor save(Doctor doctor);
    Optional<Doctor> findById(DoctorId id);
    List<Doctor> findAll();
    boolean existsByEmail(String email);
}
