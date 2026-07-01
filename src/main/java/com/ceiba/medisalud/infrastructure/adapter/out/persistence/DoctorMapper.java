package com.ceiba.medisalud.infrastructure.adapter.out.persistence;

import com.ceiba.medisalud.domain.model.doctor.Doctor;
import com.ceiba.medisalud.domain.model.doctor.DoctorId;
import com.ceiba.medisalud.domain.model.doctor.Specialty;
import com.ceiba.medisalud.domain.model.shared.Email;
import com.ceiba.medisalud.domain.model.shared.FullName;
import com.ceiba.medisalud.domain.model.shared.PhoneNumber;

class DoctorMapper {

    private DoctorMapper() {}

    static Doctor toDomain(DoctorJpaEntity e) {
        return new Doctor(
                DoctorId.of(e.getId()),
                new FullName(e.getName()),
                new Specialty(e.getSpecialty()),
                new PhoneNumber(e.getPhone()),
                new Email(e.getEmail())
        );
    }

    static DoctorJpaEntity toEntity(Doctor d) {
        DoctorJpaEntity entity = new DoctorJpaEntity();
        entity.setId(d.getId().getValue());
        entity.setName(d.getName().getValue());
        entity.setSpecialty(d.getSpecialty().getValue());
        entity.setPhone(d.getPhone() != null ? d.getPhone().getValue() : null);
        entity.setEmail(d.getEmail() != null ? d.getEmail().getValue() : null);
        return entity;
    }
}
