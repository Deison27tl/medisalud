package com.ceiba.medisalud.application.service;

import com.ceiba.medisalud.application.port.in.RegisterPatientCommand;
import com.ceiba.medisalud.domain.exception.InvalidValueException;
import com.ceiba.medisalud.domain.model.patient.Patient;
import com.ceiba.medisalud.domain.port.out.ClockPort;
import com.ceiba.medisalud.domain.port.out.PatientRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegisterPatientServiceTest {

    @Mock PatientRepositoryPort patientRepository;
    @Mock ClockPort clock;

    RegisterPatientService service;

    private static final Instant NOW = Instant.parse("2026-06-30T12:00:00Z");

    @BeforeEach
    void setUp() {
        service = new RegisterPatientService(patientRepository, clock);
    }

    private RegisterPatientCommand validCommand(LocalDate birthDate) {
        return new RegisterPatientCommand("Carlos Ruiz", "1234567", "3001234567",
                "carlos@test.com", birthDate);
    }

    private void stubClockAndDocumentFree() {
        when(clock.now()).thenReturn(NOW);
        when(patientRepository.existsByDocument(anyString())).thenReturn(false);
    }

    @Test
    void debeRegistrarPacienteValido() {
        stubClockAndDocumentFree();
        when(patientRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Patient result = service.register(validCommand(LocalDate.of(1990, 1, 1)));

        assertThat(result.getName().getValue()).isEqualTo("Carlos Ruiz");
        verify(patientRepository).save(any());
    }

    @Test
    void debeRegistrarPacienteSinFechaNacimiento() {
        stubClockAndDocumentFree();
        when(patientRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        assertThatCode(() -> service.register(validCommand(null))).doesNotThrowAnyException();
    }

    @Test
    void debeRechazarDocumentoDuplicado() {
        // clock no se usa: el servicio lanza antes de llamarlo
        when(patientRepository.existsByDocument(anyString())).thenReturn(true);

        assertThatThrownBy(() -> service.register(validCommand(null)))
                .isInstanceOf(InvalidValueException.class)
                .hasMessageContaining("documento");
        verify(patientRepository, never()).save(any());
    }

    @Test
    void debeRechazarFechaNacimientoFutura() {
        stubClockAndDocumentFree();

        assertThatThrownBy(() -> service.register(validCommand(LocalDate.of(2030, 1, 1))))
                .isInstanceOf(InvalidValueException.class);
        verify(patientRepository, never()).save(any());
    }
}
