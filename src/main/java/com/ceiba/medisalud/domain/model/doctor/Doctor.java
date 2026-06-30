package com.ceiba.medisalud.domain.model.doctor;

import com.ceiba.medisalud.domain.model.shared.Email;
import com.ceiba.medisalud.domain.model.shared.FullName;
import com.ceiba.medisalud.domain.model.shared.PhoneNumber;

import java.util.Objects;

public class Doctor {

    private final DoctorId id;
    private final FullName name;
    private final Specialty specialty;
    private final PhoneNumber phone;
    private final Email email;

    public Doctor(DoctorId id, FullName name, Specialty specialty,
                  PhoneNumber phone, Email email) {
        this.id = Objects.requireNonNull(id, "id es obligatorio");
        this.name = Objects.requireNonNull(name, "nombre es obligatorio");
        this.specialty = Objects.requireNonNull(specialty, "especialidad es obligatoria");
        this.phone = phone;
        this.email = email;
    }

    public DoctorId getId() { return id; }
    public FullName getName() { return name; }
    public Specialty getSpecialty() { return specialty; }
    public PhoneNumber getPhone() { return phone; }
    public Email getEmail() { return email; }
}
