package com.ceiba.medisalud.infrastructure;

import com.ceiba.medisalud.domain.port.out.ClockPort;
import com.ceiba.medisalud.infrastructure.adapter.in.rest.dto.AppointmentResponse;
import com.ceiba.medisalud.infrastructure.adapter.in.rest.dto.CreatePatientRequest;
import com.ceiba.medisalud.infrastructure.adapter.in.rest.dto.PatientResponse;
import com.ceiba.medisalud.infrastructure.adapter.in.rest.dto.ScheduleAppointmentRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AppointmentIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @MockBean  ClockPort clock;

    // 2026-07-01 (miércoles) no es festivo en Colombia
    private static final LocalDateTime SLOT    = LocalDateTime.of(2026, 7, 1, 10, 0);
    private static final LocalDateTime SLOT_B  = LocalDateTime.of(2026, 7, 1, 11, 0);
    private static final LocalDateTime SLOT_C  = LocalDateTime.of(2026, 7, 1, 14, 0);
    private static final LocalDateTime SLOT_D  = LocalDateTime.of(2026, 7, 1, 15, 0);

    // Instant base (1 día antes → cancelación a tiempo)
    private static final Instant NOW = Instant.parse("2026-06-30T12:00:00Z");

    // UUID de médicos sembrados en data.sql
    private static final UUID DR_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID DR_2 = UUID.fromString("22222222-2222-2222-2222-222222222222");

    @BeforeEach
    void setUp() {
        when(clock.now()).thenReturn(NOW);
    }

    // ── Helpers ─────────────────────────────────────────────────────────────

    private UUID createPatient(String name, String document) throws Exception {
        String body = objectMapper.writeValueAsString(
                new CreatePatientRequest(name, document, "3001234567",
                        "test@test.com", java.time.LocalDate.of(2000, 1, 15)));
        MvcResult result = mockMvc.perform(post("/api/pacientes")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn();
        PatientResponse response = objectMapper.readValue(
                result.getResponse().getContentAsString(), PatientResponse.class);
        return response.id();
    }

    private UUID scheduleAppointment(UUID patientId, UUID doctorId,
                                      LocalDateTime slot) throws Exception {
        String body = objectMapper.writeValueAsString(
                new ScheduleAppointmentRequest(patientId, doctorId, slot));
        MvcResult result = mockMvc.perform(post("/api/citas")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn();
        AppointmentResponse response = objectMapper.readValue(
                result.getResponse().getContentAsString(), AppointmentResponse.class);
        return response.id();
    }

    // ── Tests ───────────────────────────────────────────────────────────────

    @Test
    void postMedico_creaYDevuelve201() throws Exception {
        String body = """
                {"nombre":"Dr. Nuevo","especialidad":"Ortopedia","telefono":"555-9999","email":"nuevo@med.com"}
                """;
        mockMvc.perform(post("/api/medicos")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Dr. Nuevo")))
                .andExpect(jsonPath("$.specialty", is("Ortopedia")));
    }

    @Test
    void getMedicoSembrado_devuelve200() throws Exception {
        mockMvc.perform(get("/api/medicos/" + DR_1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Dra. María González")))
                .andExpect(jsonPath("$.specialty", is("Cardiología")));
    }

    @Test
    void postPaciente_creaYDevuelve201() throws Exception {
        mockMvc.perform(post("/api/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Ana López","documento":"9876543","telefono":"3009876543",
                                 "email":"ana@test.com","fechaNacimiento":"1990-05-20"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Ana López")));
    }

    @Test
    void agendarCita_camiñoFeliz_devuelve201YEstadoPROGRAMADA() throws Exception {
        UUID patientId = createPatient("Carlos Ruiz", "1234567");

        mockMvc.perform(post("/api/citas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ScheduleAppointmentRequest(patientId, DR_1, SLOT))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("PROGRAMADA")))
                .andExpect(jsonPath("$.doctorId", is(DR_1.toString())));
    }

    @Test
    void agendarCita_mismoDoctor_mismaFranja_RN02_devuelve409() throws Exception {
        UUID p1 = createPatient("Paciente Uno", "1111111");
        UUID p2 = createPatient("Paciente Dos", "2222222");

        scheduleAppointment(p1, DR_1, SLOT);

        mockMvc.perform(post("/api/citas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ScheduleAppointmentRequest(p2, DR_1, SLOT))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error", is("SLOT_NOT_AVAILABLE")));
    }

    @Test
    void agendarCita_mismoPaciente_mismaFranja_doctorDistinto_RN04_devuelve409() throws Exception {
        UUID patientId = createPatient("Pedro García", "3333333");

        scheduleAppointment(patientId, DR_1, SLOT);

        mockMvc.perform(post("/api/citas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ScheduleAppointmentRequest(patientId, DR_2, SLOT))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error", is("PATIENT_SLOT_CONFLICT")));
    }

    @Test
    void cancelarCita_aTiempo_noGeneraPenalizacion_devuelve200() throws Exception {
        UUID patientId = createPatient("María Pérez", "4444444");
        UUID apptId = scheduleAppointment(patientId, DR_1, SLOT);

        // clock.now() = 2026-06-30T12:00:00Z → 22h antes del slot → a tiempo
        mockMvc.perform(patch("/api/citas/" + apptId + "/cancelar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CANCELADA")))
                .andExpect(jsonPath("$.cancelledAt").isNotEmpty());
    }

    @Test
    void cancelarCita_tardia_generaPenalizacion_devuelve200() throws Exception {
        UUID patientId = createPatient("Luis Mora", "5555555");
        UUID apptId = scheduleAppointment(patientId, DR_1, SLOT);

        // 1h antes → tardía
        when(clock.now()).thenReturn(Instant.parse("2026-07-01T09:00:00Z"));

        mockMvc.perform(patch("/api/citas/" + apptId + "/cancelar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CANCELADA")));

        // Verificar que el paciente ahora tiene 1 penalización → puede seguir agendando
        when(clock.now()).thenReturn(NOW);
        mockMvc.perform(post("/api/citas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ScheduleAppointmentRequest(patientId, DR_1, SLOT_B))))
                .andExpect(status().isCreated()); // 1 penalty, no bloqueado
    }

    @Test
    void pacienteBloqueado_tresPenalizaciones_RN05_devuelve422() throws Exception {
        UUID patientId = createPatient("Bloqueado Test", "6666666");

        // Programar 3 citas
        UUID appt1 = scheduleAppointment(patientId, DR_1, SLOT);
        UUID appt2 = scheduleAppointment(patientId, DR_1, SLOT_B);
        UUID appt3 = scheduleAppointment(patientId, DR_1, SLOT_C);

        // Cancelar las 3 con tarde (< 2h antes)
        when(clock.now()).thenReturn(Instant.parse("2026-07-01T09:00:00Z")); // 1h antes de SLOT(10:00)
        mockMvc.perform(patch("/api/citas/" + appt1 + "/cancelar")).andExpect(status().isOk());

        when(clock.now()).thenReturn(Instant.parse("2026-07-01T10:00:00Z")); // 1h antes de SLOT_B(11:00)
        mockMvc.perform(patch("/api/citas/" + appt2 + "/cancelar")).andExpect(status().isOk());

        when(clock.now()).thenReturn(Instant.parse("2026-07-01T13:00:00Z")); // 1h antes de SLOT_C(14:00)
        mockMvc.perform(patch("/api/citas/" + appt3 + "/cancelar")).andExpect(status().isOk());

        // Intentar agendar una 4ª → bloqueado
        when(clock.now()).thenReturn(NOW);
        mockMvc.perform(post("/api/citas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ScheduleAppointmentRequest(patientId, DR_1, SLOT_D))))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.error", is("PATIENT_BLOCKED")));
    }

    @Test
    void reprogramarCita_RN06_cancelaViejaYCreaNew_devuelve200() throws Exception {
        UUID patientId = createPatient("Reprogramar Test", "7777777");
        UUID apptId = scheduleAppointment(patientId, DR_1, SLOT);

        String rescheduleBody = """
                {"nuevaFechaHora":"2026-07-01T11:00:00"}
                """;
        mockMvc.perform(patch("/api/citas/" + apptId + "/reprogramar")
                        .contentType(MediaType.APPLICATION_JSON).content(rescheduleBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("PROGRAMADA")))
                .andExpect(jsonPath("$.dateTime", is("2026-07-01T11:00:00")));
    }

    @Test
    void marcarAtendida_devuelve200YEstadoATENDIDA() throws Exception {
        UUID patientId = createPatient("Atendida Test", "8888888");
        UUID apptId = scheduleAppointment(patientId, DR_1, SLOT);

        mockMvc.perform(post("/api/citas/" + apptId + "/atendida"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("ATENDIDA")));
    }

    @Test
    void disponibilidad_diaLaborable_devuelveFranjasLibres() throws Exception {
        // 2026-06-30 es martes (no festivo), esperamos 20 franjas
        mockMvc.perform(get("/api/medicos/" + DR_1 + "/disponibilidad")
                        .param("fechaInicio", "2026-06-30")
                        .param("fechaFin", "2026-06-30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(20)));
    }

    @Test
    void disponibilidad_trasCitaAgendada_tieneUnaMenos() throws Exception {
        UUID patientId = createPatient("Disponibilidad Test", "9999999");
        scheduleAppointment(patientId, DR_1, LocalDateTime.of(2026, 6, 30, 10, 0));

        mockMvc.perform(get("/api/medicos/" + DR_1 + "/disponibilidad")
                        .param("fechaInicio", "2026-06-30")
                        .param("fechaFin", "2026-06-30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(19)));
    }

    @Test
    void listarCitas_filtradaPorDoctor_devuelveSoloSuyas() throws Exception {
        UUID patientId = createPatient("Lista Test", "1010101");
        scheduleAppointment(patientId, DR_1, SLOT);
        scheduleAppointment(patientId, DR_2, SLOT_B);

        mockMvc.perform(get("/api/citas").param("doctorId", DR_1.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$[0].doctorId", is(DR_1.toString())));
    }

    @Test
    void agendarEnFestivo_devuelve400() throws Exception {
        UUID patientId = createPatient("Festivo Test", "2020202");

        // 2026-06-29 es San Pedro y San Pablo (festivo colombiano)
        mockMvc.perform(post("/api/citas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ScheduleAppointmentRequest(patientId, DR_1,
                                        LocalDateTime.of(2026, 6, 29, 10, 0)))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("INVALID_SLOT")));
    }

    @Test
    void medicoInexistente_devuelve404() throws Exception {
        mockMvc.perform(get("/api/medicos/" + UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", is("DOCTOR_NOT_FOUND")));
    }
}
