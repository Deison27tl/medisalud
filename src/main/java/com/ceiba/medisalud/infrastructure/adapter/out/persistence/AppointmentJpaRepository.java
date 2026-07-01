package com.ceiba.medisalud.infrastructure.adapter.out.persistence;

import com.ceiba.medisalud.domain.model.appointment.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface AppointmentJpaRepository
        extends JpaRepository<AppointmentJpaEntity, UUID>,
                JpaSpecificationExecutor<AppointmentJpaEntity> {

    List<AppointmentJpaEntity> findByDoctorIdAndFechaHoraAndStatus(
            UUID doctorId, LocalDateTime fechaHora, AppointmentStatus status);

    List<AppointmentJpaEntity> findByPatientIdAndFechaHoraAndStatus(
            UUID patientId, LocalDateTime fechaHora, AppointmentStatus status);

    List<AppointmentJpaEntity> findByDoctorIdAndFechaHoraBetween(
            UUID doctorId, LocalDateTime from, LocalDateTime to);
}
