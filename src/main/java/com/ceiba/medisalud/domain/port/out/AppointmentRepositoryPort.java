package com.ceiba.medisalud.domain.port.out;

import com.ceiba.medisalud.domain.model.appointment.Appointment;
import com.ceiba.medisalud.domain.model.appointment.AppointmentId;
import com.ceiba.medisalud.domain.model.appointment.TimeSlot;
import com.ceiba.medisalud.domain.model.doctor.DoctorId;
import com.ceiba.medisalud.domain.model.patient.PatientId;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AppointmentRepositoryPort {
    Appointment save(Appointment appointment);
    Optional<Appointment> findById(AppointmentId id);
    List<Appointment> findActiveByDoctorAndSlot(DoctorId doctorId, TimeSlot slot);
    List<Appointment> findActiveByPatientAndSlot(PatientId patientId, TimeSlot slot);
    List<Appointment> findByDoctorAndDateRange(DoctorId doctorId, LocalDateTime from, LocalDateTime to);
    List<Appointment> findByFilters(AppointmentFilter filter);
    void deleteById(AppointmentId id);
}
