package com.ceiba.medisalud.application.service;

import com.ceiba.medisalud.application.port.in.RegisterPatientCommand;
import com.ceiba.medisalud.application.port.in.RegisterPatientUseCase;
import com.ceiba.medisalud.domain.exception.InvalidValueException;
import com.ceiba.medisalud.domain.model.patient.IdentityDocument;
import com.ceiba.medisalud.domain.model.patient.Patient;
import com.ceiba.medisalud.domain.model.patient.PatientId;
import com.ceiba.medisalud.domain.model.shared.Email;
import com.ceiba.medisalud.domain.model.shared.FullName;
import com.ceiba.medisalud.domain.model.shared.PhoneNumber;
import com.ceiba.medisalud.domain.port.out.ClockPort;
import com.ceiba.medisalud.domain.port.out.PatientRepositoryPort;

import java.time.LocalDate;
import java.time.ZoneOffset;

public class RegisterPatientService implements RegisterPatientUseCase {

    private final PatientRepositoryPort patientRepository;
    private final ClockPort clock;

    public RegisterPatientService(PatientRepositoryPort patientRepository, ClockPort clock) {
        this.patientRepository = patientRepository;
        this.clock = clock;
    }

    @Override
    public Patient register(RegisterPatientCommand cmd) {
        if (patientRepository.existsByDocument(cmd.document())) {
            throw new InvalidValueException(
                    "Ya existe un paciente con el documento: " + cmd.document());
        }
        LocalDate today = LocalDate.ofInstant(clock.now(), ZoneOffset.UTC);
        Patient patient = new Patient(
                PatientId.generate(),
                new FullName(cmd.name()),
                new IdentityDocument(cmd.document()),
                new PhoneNumber(cmd.phone()),
                new Email(cmd.email()),
                cmd.birthDate(),
                today
        );
        return patientRepository.save(patient);
    }
}
