package com.ceiba.medisalud.infrastructure.adapter.in.rest;

import com.ceiba.medisalud.application.port.in.CancelAppointmentUseCase;
import com.ceiba.medisalud.application.port.in.DeleteAppointmentUseCase;
import com.ceiba.medisalud.application.port.in.ListAppointmentsQuery;
import com.ceiba.medisalud.application.port.in.ListAppointmentsUseCase;
import com.ceiba.medisalud.application.port.in.MarkAppointmentAsAttendedUseCase;
import com.ceiba.medisalud.application.port.in.RescheduleAppointmentCommand;
import com.ceiba.medisalud.application.port.in.RescheduleAppointmentUseCase;
import com.ceiba.medisalud.application.port.in.ScheduleAppointmentCommand;
import com.ceiba.medisalud.application.port.in.ScheduleAppointmentUseCase;
import com.ceiba.medisalud.domain.model.appointment.AppointmentId;
import com.ceiba.medisalud.infrastructure.adapter.in.rest.dto.AppointmentResponse;
import com.ceiba.medisalud.infrastructure.adapter.in.rest.dto.RescheduleAppointmentRequest;
import com.ceiba.medisalud.infrastructure.adapter.in.rest.dto.ScheduleAppointmentRequest;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/citas")
public class AppointmentController {

    private final ScheduleAppointmentUseCase scheduleAppointmentUseCase;
    private final CancelAppointmentUseCase cancelAppointmentUseCase;
    private final RescheduleAppointmentUseCase rescheduleAppointmentUseCase;
    private final MarkAppointmentAsAttendedUseCase markAppointmentAsAttendedUseCase;
    private final ListAppointmentsUseCase listAppointmentsUseCase;
    private final DeleteAppointmentUseCase deleteAppointmentUseCase;

    public AppointmentController(ScheduleAppointmentUseCase scheduleAppointmentUseCase,
                                  CancelAppointmentUseCase cancelAppointmentUseCase,
                                  RescheduleAppointmentUseCase rescheduleAppointmentUseCase,
                                  MarkAppointmentAsAttendedUseCase markAppointmentAsAttendedUseCase,
                                  ListAppointmentsUseCase listAppointmentsUseCase,
                                  DeleteAppointmentUseCase deleteAppointmentUseCase) {
        this.scheduleAppointmentUseCase = scheduleAppointmentUseCase;
        this.cancelAppointmentUseCase = cancelAppointmentUseCase;
        this.rescheduleAppointmentUseCase = rescheduleAppointmentUseCase;
        this.markAppointmentAsAttendedUseCase = markAppointmentAsAttendedUseCase;
        this.listAppointmentsUseCase = listAppointmentsUseCase;
        this.deleteAppointmentUseCase = deleteAppointmentUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public AppointmentResponse schedule(@Valid @RequestBody ScheduleAppointmentRequest request) {
        return AppointmentResponse.from(scheduleAppointmentUseCase.schedule(
                new ScheduleAppointmentCommand(
                        request.pacienteId(), request.medicoId(), request.fechaHora())));
    }

    @GetMapping
    public List<AppointmentResponse> list(
            @RequestParam(required = false) UUID doctorId,
            @RequestParam(required = false) UUID patientId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return listAppointmentsUseCase.list(
                        new ListAppointmentsQuery(doctorId, patientId, status, from, to))
                .stream()
                .map(AppointmentResponse::from)
                .toList();
    }

    @PatchMapping("/{id}/cancelar")
    @Transactional
    public AppointmentResponse cancel(@PathVariable UUID id) {
        return AppointmentResponse.from(
                cancelAppointmentUseCase.cancel(AppointmentId.of(id)));
    }

    @PatchMapping("/{id}/reprogramar")
    public AppointmentResponse reschedule(
            @PathVariable UUID id,
            @Valid @RequestBody RescheduleAppointmentRequest request) {
        return AppointmentResponse.from(rescheduleAppointmentUseCase.reschedule(
                new RescheduleAppointmentCommand(id, request.nuevaFechaHora())));
    }

    @PostMapping("/{id}/atendida")
    @Transactional
    public AppointmentResponse markAsAttended(@PathVariable UUID id) {
        return AppointmentResponse.from(
                markAppointmentAsAttendedUseCase.markAsAttended(AppointmentId.of(id)));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        deleteAppointmentUseCase.delete(AppointmentId.of(id));
        return ResponseEntity.noContent().build();
    }
}
