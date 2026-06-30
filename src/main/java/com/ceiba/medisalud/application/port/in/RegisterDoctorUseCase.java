package com.ceiba.medisalud.application.port.in;

import com.ceiba.medisalud.domain.model.doctor.Doctor;

public interface RegisterDoctorUseCase {
    Doctor register(RegisterDoctorCommand command);
}
