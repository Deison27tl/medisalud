package com.ceiba.medisalud.infrastructure.adapter.in.rest;

import com.ceiba.medisalud.domain.exception.AppointmentNotFoundException;
import com.ceiba.medisalud.domain.exception.DoctorNotFoundException;
import com.ceiba.medisalud.domain.exception.InvalidSlotException;
import com.ceiba.medisalud.domain.exception.InvalidStateTransitionException;
import com.ceiba.medisalud.domain.exception.InvalidValueException;
import com.ceiba.medisalud.domain.exception.PatientBlockedException;
import com.ceiba.medisalud.domain.exception.PatientNotFoundException;
import com.ceiba.medisalud.domain.exception.PatientSlotConflictException;
import com.ceiba.medisalud.domain.exception.SlotNotAvailableException;
import com.ceiba.medisalud.infrastructure.adapter.in.rest.dto.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DoctorNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleDoctorNotFound(DoctorNotFoundException ex) {
        log.warn("Excepción de dominio [{}]: {}", ex.getClass().getSimpleName(), ex.getMessage());
        return new ErrorResponse("DOCTOR_NOT_FOUND", ex.getMessage());
    }

    @ExceptionHandler(PatientNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handlePatientNotFound(PatientNotFoundException ex) {
        log.warn("Excepción de dominio [{}]: {}", ex.getClass().getSimpleName(), ex.getMessage());
        return new ErrorResponse("PATIENT_NOT_FOUND", ex.getMessage());
    }

    @ExceptionHandler(AppointmentNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleAppointmentNotFound(AppointmentNotFoundException ex) {
        log.warn("Excepción de dominio [{}]: {}", ex.getClass().getSimpleName(), ex.getMessage());
        return new ErrorResponse("APPOINTMENT_NOT_FOUND", ex.getMessage());
    }

    @ExceptionHandler(InvalidValueException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleInvalidValue(InvalidValueException ex) {
        log.warn("Excepción de dominio [{}]: {}", ex.getClass().getSimpleName(), ex.getMessage());
        return new ErrorResponse("INVALID_VALUE", ex.getMessage());
    }

    @ExceptionHandler(InvalidSlotException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleInvalidSlot(InvalidSlotException ex) {
        log.warn("Excepción de dominio [{}]: {}", ex.getClass().getSimpleName(), ex.getMessage());
        return new ErrorResponse("INVALID_SLOT", ex.getMessage());
    }

    @ExceptionHandler(SlotNotAvailableException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleSlotNotAvailable(SlotNotAvailableException ex) {
        log.warn("Excepción de dominio [{}]: {}", ex.getClass().getSimpleName(), ex.getMessage());
        return new ErrorResponse("SLOT_NOT_AVAILABLE", ex.getMessage());
    }

    @ExceptionHandler(PatientSlotConflictException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handlePatientSlotConflict(PatientSlotConflictException ex) {
        log.warn("Excepción de dominio [{}]: {}", ex.getClass().getSimpleName(), ex.getMessage());
        return new ErrorResponse("PATIENT_SLOT_CONFLICT", ex.getMessage());
    }

    @ExceptionHandler(InvalidStateTransitionException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleInvalidStateTransition(InvalidStateTransitionException ex) {
        log.warn("Excepción de dominio [{}]: {}", ex.getClass().getSimpleName(), ex.getMessage());
        return new ErrorResponse("INVALID_STATE_TRANSITION", ex.getMessage());
    }

    @ExceptionHandler(PatientBlockedException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public ErrorResponse handlePatientBlocked(PatientBlockedException ex) {
        log.warn("Excepción de dominio [{}]: {}", ex.getClass().getSimpleName(), ex.getMessage());
        return new ErrorResponse("PATIENT_BLOCKED", ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getAllErrors().stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .collect(Collectors.joining(", "));
        return new ErrorResponse("VALIDATION_ERROR", message);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponse handleGenericException(Exception ex) {
        log.error("Error inesperado en la aplicación: {}", ex.getMessage(), ex);
        return new ErrorResponse("INTERNAL_ERROR", "Error interno del servidor");
    }
}
