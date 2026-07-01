package com.ceiba.medisalud.infrastructure.config;

import com.ceiba.medisalud.application.port.in.CancelAppointmentUseCase;
import com.ceiba.medisalud.application.port.in.DeleteAppointmentUseCase;
import com.ceiba.medisalud.application.port.in.FindAvailableSlotsUseCase;
import com.ceiba.medisalud.application.port.in.GetDoctorUseCase;
import com.ceiba.medisalud.application.port.in.GetPatientUseCase;
import com.ceiba.medisalud.application.port.in.ListAppointmentsUseCase;
import com.ceiba.medisalud.application.port.in.MarkAppointmentAsAttendedUseCase;
import com.ceiba.medisalud.application.port.in.RegisterDoctorUseCase;
import com.ceiba.medisalud.application.port.in.RegisterPatientUseCase;
import com.ceiba.medisalud.application.port.in.RescheduleAppointmentUseCase;
import com.ceiba.medisalud.application.port.in.ScheduleAppointmentUseCase;
import com.ceiba.medisalud.application.service.CancelAppointmentService;
import com.ceiba.medisalud.application.service.DeleteAppointmentService;
import com.ceiba.medisalud.application.service.FindAvailableSlotsService;
import com.ceiba.medisalud.application.service.GetDoctorService;
import com.ceiba.medisalud.application.service.GetPatientService;
import com.ceiba.medisalud.application.service.ListAppointmentsService;
import com.ceiba.medisalud.application.service.MarkAppointmentAsAttendedService;
import com.ceiba.medisalud.application.service.RegisterDoctorService;
import com.ceiba.medisalud.application.service.RegisterPatientService;
import com.ceiba.medisalud.application.service.RescheduleAppointmentService;
import com.ceiba.medisalud.application.service.ScheduleAppointmentService;
import com.ceiba.medisalud.domain.port.out.AppointmentRepositoryPort;
import com.ceiba.medisalud.domain.port.out.ClockPort;
import com.ceiba.medisalud.domain.port.out.DoctorRepositoryPort;
import com.ceiba.medisalud.domain.port.out.HolidayPort;
import com.ceiba.medisalud.domain.port.out.PatientRepositoryPort;
import com.ceiba.medisalud.infrastructure.adapter.out.persistence.AppointmentJpaRepository;
import com.ceiba.medisalud.infrastructure.adapter.out.persistence.AppointmentRepositoryAdapter;
import com.ceiba.medisalud.infrastructure.adapter.out.persistence.DoctorJpaRepository;
import com.ceiba.medisalud.infrastructure.adapter.out.persistence.DoctorRepositoryAdapter;
import com.ceiba.medisalud.infrastructure.adapter.out.persistence.InMemoryHolidayAdapter;
import com.ceiba.medisalud.infrastructure.adapter.out.persistence.PatientJpaRepository;
import com.ceiba.medisalud.infrastructure.adapter.out.persistence.PatientRepositoryAdapter;
import com.ceiba.medisalud.infrastructure.adapter.out.time.SystemClockAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    // ── Output ports ────────────────────────────────────────────────────────

    @Bean
    ClockPort clockPort() {
        return new SystemClockAdapter();
    }

    @Bean
    HolidayPort holidayPort() {
        return new InMemoryHolidayAdapter();
    }

    @Bean
    DoctorRepositoryPort doctorRepositoryPort(DoctorJpaRepository jpa) {
        return new DoctorRepositoryAdapter(jpa);
    }

    @Bean
    PatientRepositoryPort patientRepositoryPort(PatientJpaRepository jpa) {
        return new PatientRepositoryAdapter(jpa);
    }

    @Bean
    AppointmentRepositoryPort appointmentRepositoryPort(AppointmentJpaRepository jpa) {
        return new AppointmentRepositoryAdapter(jpa);
    }

    // ── Use cases ────────────────────────────────────────────────────────────

    @Bean
    RegisterDoctorUseCase registerDoctorUseCase(DoctorRepositoryPort doctorRepo) {
        return new RegisterDoctorService(doctorRepo);
    }

    @Bean
    GetDoctorUseCase getDoctorUseCase(DoctorRepositoryPort doctorRepo) {
        return new GetDoctorService(doctorRepo);
    }

    @Bean
    RegisterPatientUseCase registerPatientUseCase(PatientRepositoryPort patientRepo,
                                                   ClockPort clock) {
        return new RegisterPatientService(patientRepo, clock);
    }

    @Bean
    GetPatientUseCase getPatientUseCase(PatientRepositoryPort patientRepo) {
        return new GetPatientService(patientRepo);
    }

    @Bean
    ScheduleAppointmentUseCase scheduleAppointmentUseCase(
            AppointmentRepositoryPort appointmentRepo,
            DoctorRepositoryPort doctorRepo,
            PatientRepositoryPort patientRepo,
            HolidayPort holidayPort,
            ClockPort clock) {
        return new ScheduleAppointmentService(appointmentRepo, doctorRepo, patientRepo,
                holidayPort, clock);
    }

    @Bean
    CancelAppointmentUseCase cancelAppointmentUseCase(
            AppointmentRepositoryPort appointmentRepo,
            PatientRepositoryPort patientRepo,
            ClockPort clock) {
        return new CancelAppointmentService(appointmentRepo, patientRepo, clock);
    }

    @Bean
    RescheduleAppointmentUseCase rescheduleAppointmentUseCase(
            AppointmentRepositoryPort appointmentRepo,
            CancelAppointmentUseCase cancelUseCase,
            ScheduleAppointmentUseCase scheduleUseCase) {
        return new RescheduleAppointmentService(appointmentRepo, cancelUseCase, scheduleUseCase);
    }

    @Bean
    FindAvailableSlotsUseCase findAvailableSlotsUseCase(
            AppointmentRepositoryPort appointmentRepo,
            HolidayPort holidayPort) {
        return new FindAvailableSlotsService(appointmentRepo, holidayPort);
    }

    @Bean
    MarkAppointmentAsAttendedUseCase markAppointmentAsAttendedUseCase(
            AppointmentRepositoryPort appointmentRepo) {
        return new MarkAppointmentAsAttendedService(appointmentRepo);
    }

    @Bean
    ListAppointmentsUseCase listAppointmentsUseCase(AppointmentRepositoryPort appointmentRepo) {
        return new ListAppointmentsService(appointmentRepo);
    }

    @Bean
    DeleteAppointmentUseCase deleteAppointmentUseCase(AppointmentRepositoryPort appointmentRepo) {
        return new DeleteAppointmentService(appointmentRepo);
    }
}
