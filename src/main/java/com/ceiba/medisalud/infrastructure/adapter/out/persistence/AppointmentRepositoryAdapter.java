package com.ceiba.medisalud.infrastructure.adapter.out.persistence;

import com.ceiba.medisalud.domain.model.appointment.Appointment;
import com.ceiba.medisalud.domain.model.appointment.AppointmentId;
import com.ceiba.medisalud.domain.model.appointment.AppointmentStatus;
import com.ceiba.medisalud.domain.model.appointment.TimeSlot;
import com.ceiba.medisalud.domain.model.doctor.DoctorId;
import com.ceiba.medisalud.domain.model.patient.PatientId;
import com.ceiba.medisalud.domain.port.out.AppointmentFilter;
import com.ceiba.medisalud.domain.port.out.AppointmentRepositoryPort;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AppointmentRepositoryAdapter implements AppointmentRepositoryPort {

    private final AppointmentJpaRepository jpa;

    public AppointmentRepositoryAdapter(AppointmentJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Appointment save(Appointment appointment) {
        return AppointmentMapper.toDomain(jpa.save(AppointmentMapper.toEntity(appointment)));
    }

    @Override
    public Optional<Appointment> findById(AppointmentId id) {
        return jpa.findById(id.getValue()).map(AppointmentMapper::toDomain);
    }

    @Override
    public List<Appointment> findActiveByDoctorAndSlot(DoctorId doctorId, TimeSlot slot) {
        return jpa.findByDoctorIdAndFechaHoraAndStatus(
                        doctorId.getValue(), slot.getValue(), AppointmentStatus.PROGRAMADA)
                .stream()
                .map(AppointmentMapper::toDomain)
                .toList();
    }

    @Override
    public List<Appointment> findActiveByPatientAndSlot(PatientId patientId, TimeSlot slot) {
        return jpa.findByPatientIdAndFechaHoraAndStatus(
                        patientId.getValue(), slot.getValue(), AppointmentStatus.PROGRAMADA)
                .stream()
                .map(AppointmentMapper::toDomain)
                .toList();
    }

    @Override
    public List<Appointment> findByDoctorAndDateRange(DoctorId doctorId,
                                                       LocalDateTime from, LocalDateTime to) {
        return jpa.findByDoctorIdAndFechaHoraBetween(doctorId.getValue(), from, to)
                .stream()
                .map(AppointmentMapper::toDomain)
                .toList();
    }

    @Override
    public List<Appointment> findByFilters(AppointmentFilter filter) {
        Specification<AppointmentJpaEntity> spec = buildSpec(filter);
        return jpa.findAll(spec).stream().map(AppointmentMapper::toDomain).toList();
    }

    @Override
    public void deleteById(AppointmentId id) {
        jpa.deleteById(id.getValue());
    }

    private Specification<AppointmentJpaEntity> buildSpec(AppointmentFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (filter.doctorId() != null) {
                predicates.add(cb.equal(root.get("doctorId"), filter.doctorId().getValue()));
            }
            if (filter.patientId() != null) {
                predicates.add(cb.equal(root.get("patientId"), filter.patientId().getValue()));
            }
            if (filter.status() != null) {
                predicates.add(cb.equal(root.get("status"), filter.status()));
            }
            if (filter.from() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("fechaHora"), filter.from()));
            }
            if (filter.to() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("fechaHora"), filter.to()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
