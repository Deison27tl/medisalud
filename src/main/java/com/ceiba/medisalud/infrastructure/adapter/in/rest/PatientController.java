package com.ceiba.medisalud.infrastructure.adapter.in.rest;

import com.ceiba.medisalud.application.port.in.GetPatientUseCase;
import com.ceiba.medisalud.application.port.in.RegisterPatientCommand;
import com.ceiba.medisalud.application.port.in.RegisterPatientUseCase;
import com.ceiba.medisalud.infrastructure.adapter.in.rest.dto.CreatePatientRequest;
import com.ceiba.medisalud.infrastructure.adapter.in.rest.dto.PatientResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/pacientes")
public class PatientController {

    private final RegisterPatientUseCase registerPatientUseCase;
    private final GetPatientUseCase getPatientUseCase;

    public PatientController(RegisterPatientUseCase registerPatientUseCase,
                              GetPatientUseCase getPatientUseCase) {
        this.registerPatientUseCase = registerPatientUseCase;
        this.getPatientUseCase = getPatientUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public PatientResponse register(@Valid @RequestBody CreatePatientRequest request) {
        return PatientResponse.from(registerPatientUseCase.register(
                new RegisterPatientCommand(request.nombre(), request.documento(),
                        request.telefono(), request.email(), request.fechaNacimiento())));
    }

    @GetMapping("/{id}")
    public PatientResponse getById(@PathVariable UUID id) {
        return PatientResponse.from(getPatientUseCase.getById(id));
    }
}
