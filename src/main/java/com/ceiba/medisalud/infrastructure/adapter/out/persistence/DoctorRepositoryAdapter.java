package com.ceiba.medisalud.infrastructure.adapter.out.persistence;

import com.ceiba.medisalud.domain.model.doctor.Doctor;
import com.ceiba.medisalud.domain.model.doctor.DoctorId;
import com.ceiba.medisalud.domain.port.out.DoctorRepositoryPort;

import java.util.List;
import java.util.Optional;

public class DoctorRepositoryAdapter implements DoctorRepositoryPort {

    private final DoctorJpaRepository jpa;

    public DoctorRepositoryAdapter(DoctorJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Doctor save(Doctor doctor) {
        return DoctorMapper.toDomain(jpa.save(DoctorMapper.toEntity(doctor)));
    }

    @Override
    public Optional<Doctor> findById(DoctorId id) {
        return jpa.findById(id.getValue()).map(DoctorMapper::toDomain);
    }

    @Override
    public List<Doctor> findAll() {
        return jpa.findAll().stream().map(DoctorMapper::toDomain).toList();
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpa.existsByEmail(email);
    }
}
