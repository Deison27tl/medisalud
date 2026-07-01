package com.ceiba.medisalud.infrastructure.adapter.in.rest;

import com.ceiba.medisalud.application.port.in.FindAvailableSlotsUseCase;
import com.ceiba.medisalud.application.port.in.GetDoctorUseCase;
import com.ceiba.medisalud.application.port.in.RegisterDoctorCommand;
import com.ceiba.medisalud.application.port.in.RegisterDoctorUseCase;
import com.ceiba.medisalud.domain.model.doctor.DoctorId;
import com.ceiba.medisalud.infrastructure.adapter.in.rest.dto.AvailableSlotResponse;
import com.ceiba.medisalud.infrastructure.adapter.in.rest.dto.CreateDoctorRequest;
import com.ceiba.medisalud.infrastructure.adapter.in.rest.dto.DoctorResponse;
import com.ceiba.medisalud.infrastructure.adapter.in.rest.dto.ErrorResponse;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/medicos")
public class DoctorController {

    private final RegisterDoctorUseCase registerDoctorUseCase;
    private final GetDoctorUseCase getDoctorUseCase;
    private final FindAvailableSlotsUseCase findAvailableSlotsUseCase;

    public DoctorController(RegisterDoctorUseCase registerDoctorUseCase,
                             GetDoctorUseCase getDoctorUseCase,
                             FindAvailableSlotsUseCase findAvailableSlotsUseCase) {
        this.registerDoctorUseCase = registerDoctorUseCase;
        this.getDoctorUseCase = getDoctorUseCase;
        this.findAvailableSlotsUseCase = findAvailableSlotsUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public DoctorResponse register(@Valid @RequestBody CreateDoctorRequest request) {
        return DoctorResponse.from(registerDoctorUseCase.register(
                new RegisterDoctorCommand(request.nombre(), request.especialidad(),
                        request.telefono(), request.email())));
    }

    @GetMapping("/{id}")
    public DoctorResponse getById(@PathVariable UUID id) {
        return DoctorResponse.from(getDoctorUseCase.getById(id));
    }

    @GetMapping("/{id}/disponibilidad")
    public ResponseEntity<?> getAvailableSlots(
            @PathVariable UUID id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        if (fechaInicio == null || fechaFin == null) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("MISSING_PARAM",
                            "Los parámetros fechaInicio y fechaFin son obligatorios (formato: yyyy-MM-dd)"));
        }
        List<AvailableSlotResponse> slots = findAvailableSlotsUseCase
                .findAvailable(DoctorId.of(id), fechaInicio, fechaFin)
                .stream()
                .map(AvailableSlotResponse::from)
                .toList();
        return ResponseEntity.ok(slots);
    }
}
