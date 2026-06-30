package com.ceiba.medisalud.application.service;

import com.ceiba.medisalud.application.port.in.ScheduleAppointmentCommand;
import com.ceiba.medisalud.application.port.in.ScheduleAppointmentUseCase;
import com.ceiba.medisalud.domain.exception.DoctorNotFoundException;
import com.ceiba.medisalud.domain.exception.InvalidSlotException;
import com.ceiba.medisalud.domain.exception.PatientBlockedException;
import com.ceiba.medisalud.domain.exception.PatientNotFoundException;
import com.ceiba.medisalud.domain.exception.PatientSlotConflictException;
import com.ceiba.medisalud.domain.exception.SlotNotAvailableException;
import com.ceiba.medisalud.domain.model.appointment.Appointment;
import com.ceiba.medisalud.domain.model.appointment.AppointmentId;
import com.ceiba.medisalud.domain.model.appointment.TimeSlot;
import com.ceiba.medisalud.domain.model.doctor.Doctor;
import com.ceiba.medisalud.domain.model.doctor.DoctorId;
import com.ceiba.medisalud.domain.model.patient.Patient;
import com.ceiba.medisalud.domain.model.patient.PatientId;
import com.ceiba.medisalud.domain.port.out.AppointmentRepositoryPort;
import com.ceiba.medisalud.domain.port.out.ClockPort;
import com.ceiba.medisalud.domain.port.out.DoctorRepositoryPort;
import com.ceiba.medisalud.domain.port.out.HolidayPort;
import com.ceiba.medisalud.domain.port.out.PatientRepositoryPort;

public class ScheduleAppointmentService implements ScheduleAppointmentUseCase {

    private final AppointmentRepositoryPort appointmentRepository;
    private final DoctorRepositoryPort doctorRepository;
    private final PatientRepositoryPort patientRepository;
    private final HolidayPort holidayPort;
    private final ClockPort clock;

    public ScheduleAppointmentService(
            AppointmentRepositoryPort appointmentRepository,
            DoctorRepositoryPort doctorRepository,
            PatientRepositoryPort patientRepository,
            HolidayPort holidayPort,
            ClockPort clock) {
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.holidayPort = holidayPort;
        this.clock = clock;
    }

    @Override
    public Appointment schedule(ScheduleAppointmentCommand cmd) {
        // RN-01: valida franja (lanza InvalidSlotException si no es válida)
        TimeSlot slot = new TimeSlot(cmd.dateTime());

        // RN-01: festivos
        if (holidayPort.isHoliday(cmd.dateTime().toLocalDate())) {
            throw new InvalidSlotException("No hay atencion en dias festivos");
        }

        DoctorId doctorId = DoctorId.of(cmd.doctorId());
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new DoctorNotFoundException(cmd.doctorId().toString()));

        PatientId patientId = PatientId.of(cmd.patientId());
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new PatientNotFoundException(cmd.patientId().toString()));

        // RN-05: paciente bloqueado
        if (patient.isBlocked(clock.now())) {
            throw new PatientBlockedException(
                    "El paciente tiene 3 o mas cancelaciones tardias en los ultimos 30 dias");
        }

        // RN-02: franja ocupada por el medico
        if (!appointmentRepository.findActiveByDoctorAndSlot(doctorId, slot).isEmpty()) {
            throw new SlotNotAvailableException(
                    "El medico ya tiene una cita activa en la franja: " + slot);
        }

        // RN-04: franja ocupada por el paciente
        if (!appointmentRepository.findActiveByPatientAndSlot(patientId, slot).isEmpty()) {
            throw new PatientSlotConflictException(
                    "El paciente ya tiene una cita activa en la franja: " + slot);
        }

        Appointment appointment = new Appointment(AppointmentId.generate(), patientId, doctorId, slot);
        return appointmentRepository.save(appointment);
    }
}
