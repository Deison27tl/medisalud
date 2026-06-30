package com.ceiba.medisalud.application.service;

import com.ceiba.medisalud.application.port.in.RegisterDoctorCommand;
import com.ceiba.medisalud.domain.exception.InvalidValueException;
import com.ceiba.medisalud.domain.model.doctor.Doctor;
import com.ceiba.medisalud.domain.port.out.DoctorRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegisterDoctorServiceTest {

    @Mock DoctorRepositoryPort doctorRepository;

    RegisterDoctorService service;

    @BeforeEach
    void setUp() {
        service = new RegisterDoctorService(doctorRepository);
    }

    @Test
    void debeRegistrarMedicoValido() {
        when(doctorRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Doctor result = service.register(
                new RegisterDoctorCommand("Dra. Maria Gonzalez", "Cardiologia", "555-1001",
                        "maria@medisalud.com"));

        assertThat(result.getName().getValue()).isEqualTo("Dra. Maria Gonzalez");
        assertThat(result.getSpecialty().getValue()).isEqualTo("Cardiologia");
        verify(doctorRepository).save(any());
    }

    @Test
    void debeRegistrarMedicoSinTelefonoNiEmail() {
        when(doctorRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        assertThatCode(() -> service.register(
                new RegisterDoctorCommand("Dr. Carlos Ruiz", "Pediatria", null, null)))
                .doesNotThrowAnyException();
    }

    @Test
    void debeRechazarNombreInvalido() {
        assertThatThrownBy(() -> service.register(
                new RegisterDoctorCommand("AB", "Pediatria", null, null)))
                .isInstanceOf(InvalidValueException.class);
        verifyNoInteractions(doctorRepository);
    }

    @Test
    void debeRechazarEspecialidadVacia() {
        assertThatThrownBy(() -> service.register(
                new RegisterDoctorCommand("Dr. Juan", "", null, null)))
                .isInstanceOf(InvalidValueException.class);
        verifyNoInteractions(doctorRepository);
    }
}
