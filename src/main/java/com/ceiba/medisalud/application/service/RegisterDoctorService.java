package com.ceiba.medisalud.application.service;

import com.ceiba.medisalud.application.port.in.RegisterDoctorCommand;
import com.ceiba.medisalud.application.port.in.RegisterDoctorUseCase;
import com.ceiba.medisalud.domain.model.doctor.Doctor;
import com.ceiba.medisalud.domain.model.doctor.DoctorId;
import com.ceiba.medisalud.domain.model.doctor.Specialty;
import com.ceiba.medisalud.domain.model.shared.Email;
import com.ceiba.medisalud.domain.model.shared.FullName;
import com.ceiba.medisalud.domain.model.shared.PhoneNumber;
import com.ceiba.medisalud.domain.port.out.DoctorRepositoryPort;

public class RegisterDoctorService implements RegisterDoctorUseCase {

    private final DoctorRepositoryPort doctorRepository;

    public RegisterDoctorService(DoctorRepositoryPort doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    @Override
    public Doctor register(RegisterDoctorCommand cmd) {
        Doctor doctor = new Doctor(
                DoctorId.generate(),
                new FullName(cmd.name()),
                new Specialty(cmd.specialty()),
                new PhoneNumber(cmd.phone()),
                new Email(cmd.email())
        );
        return doctorRepository.save(doctor);
    }
}
