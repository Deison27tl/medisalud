package com.ceiba.medisalud.application.service;

import com.ceiba.medisalud.application.port.in.CancelAppointmentUseCase;
import com.ceiba.medisalud.application.port.in.RescheduleAppointmentCommand;
import com.ceiba.medisalud.application.port.in.RescheduleAppointmentUseCase;
import com.ceiba.medisalud.application.port.in.ScheduleAppointmentCommand;
import com.ceiba.medisalud.application.port.in.ScheduleAppointmentUseCase;
import com.ceiba.medisalud.domain.exception.AppointmentNotFoundException;
import com.ceiba.medisalud.domain.model.appointment.Appointment;
import com.ceiba.medisalud.domain.model.appointment.AppointmentId;
import com.ceiba.medisalud.domain.port.out.AppointmentRepositoryPort;
import org.springframework.transaction.annotation.Transactional;

// @Transactional aquí (excepción justificada): la atomicidad cancel+schedule es un
// requisito intrínseco de RN-06, no un detalle de cómo se expone por HTTP.
// Colocarla en el servicio garantiza atomicidad desde cualquier adaptador de entrada.
public class RescheduleAppointmentService implements RescheduleAppointmentUseCase {

    private final AppointmentRepositoryPort appointmentRepository;
    private final CancelAppointmentUseCase cancelAppointmentUseCase;
    private final ScheduleAppointmentUseCase scheduleAppointmentUseCase;

    public RescheduleAppointmentService(
            AppointmentRepositoryPort appointmentRepository,
            CancelAppointmentUseCase cancelAppointmentUseCase,
            ScheduleAppointmentUseCase scheduleAppointmentUseCase) {
        this.appointmentRepository = appointmentRepository;
        this.cancelAppointmentUseCase = cancelAppointmentUseCase;
        this.scheduleAppointmentUseCase = scheduleAppointmentUseCase;
    }

    @Override
    @Transactional
    public Appointment reschedule(RescheduleAppointmentCommand cmd) {
        AppointmentId id = AppointmentId.of(cmd.appointmentId());

        Appointment existing = appointmentRepository.findById(id)
                .orElseThrow(() -> new AppointmentNotFoundException(cmd.appointmentId().toString()));

        // RN-06: cancelar la cita original (penaliza si antelación < 2h)
        cancelAppointmentUseCase.cancel(id);

        // RN-06: crear la nueva cita — si falla, @Transactional revierte el cancel
        return scheduleAppointmentUseCase.schedule(new ScheduleAppointmentCommand(
                existing.getPatientId().getValue(),
                existing.getDoctorId().getValue(),
                cmd.newDateTime()
        ));
    }
}
