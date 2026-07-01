# MediSalud — Sistema de Agendamiento de Citas Médicas

MVP de backend para la gestión de citas médicas: permite registrar médicos y pacientes, consultar disponibilidad por franja horaria, agendar, cancelar, reprogramar y marcar citas como atendidas. El alcance es exclusivamente backend REST (JSON sobre HTTP); no incluye autenticación, autorización ni interfaz de usuario.

---

## Tabla de contenidos

1. [Arquitectura](#arquitectura)
2. [Tecnologías utilizadas](#tecnologías-utilizadas)
3. [Estructura del proyecto](#estructura-del-proyecto)
4. [Cómo ejecutar localmente](#cómo-ejecutar-localmente)
5. [Cómo ejecutar los tests](#cómo-ejecutar-los-tests)
6. [Endpoints de la API](#endpoints-de-la-api)
7. [Reglas de negocio implementadas](#reglas-de-negocio-implementadas)
8. [Supuestos de negocio](#supuestos-de-negocio)
9. [Decisiones de diseño destacadas](#decisiones-de-diseño-destacadas)

---

## Arquitectura

### Por qué Arquitectura Hexagonal (Ports & Adapters)

El dominio de agendamiento médico contiene reglas de negocio complejas e interdependientes (ventanas horarias, festivos, penalizaciones acumuladas, atomicidad de reprogramación). Se eligió la **Arquitectura Hexagonal** por tres razones principales:

- **Dominio testeable sin framework**: las reglas de negocio en `domain/` y `application/` se prueban con JUnit puro y Mockito; ninguna clase del dominio importa Spring, JPA ni ningún framework.
- **Libertad de cambiar la infraestructura**: sustituir H2 por PostgreSQL, o cambiar de JPA a JDBC plano, no requiere modificar ni una línea del dominio o los casos de uso.
- **Trazabilidad de reglas**: cada regla de negocio vive en una clase concreta y fácilmente localizable, no dispersa entre controladores, entidades JPA y servicios Spring mezclados.

### Diagrama de capas y flujo de dependencias

```
┌─────────────────────────────────────────────────────────────────┐
│  INFRAESTRUCTURA                                                 │
│                                                                  │
│  [REST Controller] ──→ [Use Case Port (in)] ──→ [App Service]  │
│       │                                               │          │
│  [Request/Response DTOs]                    [Repository Port]   │
│                                                       │          │
│                                             [JPA Adapter]       │
│                                                       │          │
│                                             [Spring Data JPA]   │
│                                             [H2 / PostgreSQL]   │
├─────────────────────────────────────────────────────────────────┤
│  APLICACIÓN                                                      │
│                                                                  │
│  [ScheduleAppointmentService]  [CancelAppointmentService]       │
│  [RescheduleAppointmentService] [FindAvailableSlotsService] … │
├─────────────────────────────────────────────────────────────────┤
│  DOMINIO  ← nunca importa nada de las capas superiores          │
│                                                                  │
│  [Appointment]  [Doctor]  [Patient]  [TimeSlot]  [Penalty]     │
│  [DomainException y subclases]  [Port interfaces (out)]        │
└─────────────────────────────────────────────────────────────────┘

Regla de dependencia: infrastructure → application → domain
                      Nunca al revés.
```

### Descripción de cada capa

| Capa | Paquete | Responsabilidad |
|------|---------|-----------------|
| **Dominio** | `domain/` | Modelos ricos (Aggregate Roots, Value Objects), excepciones de negocio, interfaces de puertos de salida. Zero dependencias externas. |
| **Aplicación** | `application/` | Casos de uso (orquestación de dominio y puertos), comandos/queries como records Java 17. Solo importa `domain/`. |
| **Infraestructura** | `infrastructure/` | Adaptadores REST (controllers, DTOs), persistencia (JPA entities, repos, mappers), configuración Spring (`BeanConfiguration`). Importa todo. |

### Por qué `ClockPort` es clave para TDD determinista

Ninguna clase del dominio o la aplicación llama a `Instant.now()` directamente. En su lugar, inyectan `ClockPort` (una interfaz con un único método `Instant now()`). Esto permite que cada test controle el tiempo con precisión de nanosegundos:

- En tests unitarios: `@Mock ClockPort clock` + `when(clock.now()).thenReturn(NOW)`
- En tests de integración: `@MockBean ClockPort clock` para fijar el instante exacto de cada operación

Sin `ClockPort`, sería imposible probar de forma determinista escenarios como "cancelación exactamente a 2 horas del slot" o "paciente con 3 penalizaciones en los últimos 30 días".

---

## Tecnologías utilizadas

| Tecnología | Versión | Justificación |
|------------|---------|---------------|
| Java | 17 LTS | Records para comandos/queries, `List.of()`, `toList()`, sealed classes del ecosistema. |
| Spring Boot | 3.5.0 | Infraestructura web + JPA auto-configurada; la versión más reciente con soporte Jakarta EE 10. |
| Spring Data JPA | (incluida en Boot 3.5) | Implementación de repositorios con mínimo boilerplate; `JpaSpecificationExecutor` para filtros dinámicos. |
| Hibernate | 6.x (transitivo) | ORM estable con soporte nativo de UUID, enums como String y LocalDateTime. |
| H2 | 2.x (runtime) | Base de datos en memoria elegida para el MVP porque permite ejecución sin infraestructura externa, seed declarativo vía `data.sql`, y base limpia en cada ejecución de tests. En producción se reemplazaría cambiando únicamente la configuración de `datasource`, sin tocar dominio ni casos de uso. |
| Bean Validation | 3.x (Jakarta) | Validación declarativa de DTOs en la capa REST con `@NotBlank`, `@NotNull`. |
| JUnit 5 | 5.x (transitivo) | Framework de tests; `@ExtendWith`, `@Test`, `@BeforeEach`. |
| Mockito | 5.x (transitivo) | Mocks estrictos vía `MockitoExtension`; detecta stubs declarados pero no utilizados. |
| AssertJ | 3.x (transitivo) | Aserciones fluidas y legibles (`assertThat`, `assertThatThrownBy`). |
| JaCoCo | 0.8.11 | Reporte de cobertura de código generado en `target/site/jacoco/`. |
| Maven | 3.8+ | Gestión de dependencias y ciclo de vida del proyecto. |
| Lombok | (latest BOM) | `@Getter`, `@Setter`, `@NoArgsConstructor` en entidades JPA para reducir boilerplate. |

---

## Estructura del proyecto

```
medisalud/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/ceiba/medisalud/
│   │   │   ├── MedisaludApplication.java          # Punto de entrada Spring Boot
│   │   │   │
│   │   │   ├── domain/                            # ← Capa de dominio (zero dependencias)
│   │   │   │   ├── exception/                     # DomainException y 8 subclases tipadas
│   │   │   │   ├── model/
│   │   │   │   │   ├── appointment/               # Appointment (AR), TimeSlot, AppointmentId, AppointmentStatus
│   │   │   │   │   ├── doctor/                    # Doctor (AR), DoctorId, Specialty
│   │   │   │   │   ├── patient/                   # Patient (AR), PatientId, Penalty, IdentityDocument
│   │   │   │   │   └── shared/                    # Value Objects transversales: FullName, Email, PhoneNumber
│   │   │   │   └── port/out/                      # Interfaces: *RepositoryPort, ClockPort, HolidayPort, AppointmentFilter
│   │   │   │
│   │   │   ├── application/                       # ← Capa de aplicación (solo importa domain/)
│   │   │   │   ├── port/in/                       # Interfaces de casos de uso + comandos/queries (records)
│   │   │   │   └── service/                       # 10 implementaciones de casos de uso (POJO, sin @Service)
│   │   │   │
│   │   │   └── infrastructure/                    # ← Capa de infraestructura (importa todo)
│   │   │       ├── adapter/
│   │   │       │   ├── in/rest/                   # Controllers REST, GlobalExceptionHandler
│   │   │       │   │   └── dto/                   # Request records (Bean Validation) + Response records
│   │   │       │   └── out/
│   │   │       │       ├── persistence/           # JPA entities, Spring Data repos, mappers, adapters, InMemoryHolidayAdapter
│   │   │       │       └── time/                  # SystemClockAdapter
│   │   │       └── config/
│   │   │           └── BeanConfiguration.java     # Cablea todos los beans sin @Component en dominio/aplicación
│   │   │
│   │   └── resources/
│   │       ├── application.properties             # H2, JPA, Jackson, encoding UTF-8
│   │       └── data.sql                           # Seed: 3 médicos con UUIDs fijos
│   │
│   └── test/
│       └── java/com/ceiba/medisalud/
│           ├── domain/                            # Tests de Value Objects y Aggregate Roots (sin mocks)
│           ├── application/service/               # Tests unitarios de los 8 servicios de aplicación
│           └── infrastructure/
│               └── AppointmentIntegrationTest.java # 16 tests @SpringBootTest + MockMvc + @Transactional
```

---

## Cómo ejecutar localmente

**Requisitos previos:** Java 17+, Maven 3.8+

```bash
git clone <url-del-repositorio>
cd medisalud

# Compilar y ejecutar
mvn spring-boot:run
```

Una vez iniciado:

- **API REST:** `http://localhost:8080`
- **Consola H2:** `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:medisaluddb`
  - Usuario: `sa` | Contraseña: *(vacía)*

> Al arrancar, `data.sql` siembra automáticamente 3 médicos con UUIDs conocidos (ver sección [Endpoints](#endpoints-de-la-api)).

---

## Despliegue en producción

La API está desplegada en un servidor Ubuntu 22.04 y accesible públicamente:

- **Base URL:** `http://46.183.114.247:8081`
- **Ejemplo:** `http://46.183.114.247:8081/api/medicos/11111111-1111-1111-1111-111111111111`

---

## Cómo ejecutar los tests

```bash
# Ejecutar los 118 tests
mvn test

# Ejecutar tests + generar reporte de cobertura JaCoCo
mvn test jacoco:report

# Reporte de cobertura en:
# target/site/jacoco/index.html
```

### Distribución de tests por capa

| Capa | Tests | Descripción |
|------|-------|-------------|
| Dominio | ~60 | Value Objects, Aggregate Roots, reglas de negocio puras (sin mocks) |
| Aplicación | ~42 | Tests unitarios de los 8 servicios con Mockito (stubs estrictos) |
| Integración | 16 | `@SpringBootTest` + `MockMvc` + H2 + `@MockBean ClockPort` |
| **Total** | **118** | **0 Failures, 0 Errors** |

Los tests de aplicación usan **Mockito strict stubbing** (`MockitoExtension`): cada test declara únicamente los stubs que realmente invoca, y Mockito falla si alguno queda sin usar. Esto detecta tests con setup excesivo que podría enmascarar bugs.

---

## Endpoints de la API

### Resumen

| Método | URL | Descripción | Status éxito |
|--------|-----|-------------|:------------:|
| `POST` | `/api/medicos` | Registrar médico | `201` |
| `GET` | `/api/medicos/{id}` | Obtener médico por ID | `200` |
| `GET` | `/api/medicos/{id}/disponibilidad` | Franjas disponibles (`from`, `to`) | `200` |
| `POST` | `/api/pacientes` | Registrar paciente | `201` |
| `GET` | `/api/pacientes/{id}` | Obtener paciente por ID | `200` |
| `POST` | `/api/citas` | Agendar cita | `201` |
| `GET` | `/api/citas` | Listar citas con filtros opcionales | `200` |
| `PATCH` | `/api/citas/{id}/cancelar` | Cancelar cita | `200` |
| `PATCH` | `/api/citas/{id}/reprogramar` | Reprogramar cita (RN-06) | `200` |
| `POST` | `/api/citas/{id}/atendida` | Marcar como atendida | `200` |

> Los médicos pre-cargados tienen estos UUIDs fijos:
> - `11111111-1111-1111-1111-111111111111` — Dra. María González (Cardiología)
> - `22222222-2222-2222-2222-222222222222` — Dr. José Rodríguez (Neurología)
> - `33333333-3333-3333-3333-333333333333` — Dr. Ana Martínez (Pediatría)

---

### `POST /api/medicos` — Registrar médico

```bash
curl -s -X POST http://localhost:8080/api/medicos \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Dr. Luis Herrera",
    "specialty": "Dermatología",
    "phone": "555-4004",
    "email": "luis@medisalud.com"
  }' | jq
```

**Respuesta exitosa `201`:**
```json
{
  "id": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "name": "Dr. Luis Herrera",
  "specialty": "Dermatología",
  "phone": "555-4004",
  "email": "luis@medisalud.com"
}
```

**Error `400` — nombre vacío:**
```json
{ "error": "VALIDATION_ERROR", "message": "El nombre es obligatorio" }
```

---

### `GET /api/medicos/{id}` — Obtener médico por ID

```bash
curl -s http://localhost:8080/api/medicos/11111111-1111-1111-1111-111111111111 | jq
```

**Respuesta exitosa `200`:**
```json
{
  "id": "11111111-1111-1111-1111-111111111111",
  "name": "Dra. María González",
  "specialty": "Cardiología",
  "phone": "555-1001",
  "email": "maria@medisalud.com"
}
```

**Error `404`:**
```json
{ "error": "DOCTOR_NOT_FOUND", "message": "Médico no encontrado: <uuid>" }
```

---

### `GET /api/medicos/{id}/disponibilidad` — Consultar disponibilidad

```bash
curl -s "http://localhost:8080/api/medicos/11111111-1111-1111-1111-111111111111/disponibilidad?from=2026-07-01&to=2026-07-01" | jq
```

**Respuesta exitosa `200`** (miércoles sin citas = 20 franjas):
```json
[
  { "dateTime": "2026-07-01T08:00:00" },
  { "dateTime": "2026-07-01T08:30:00" },
  { "dateTime": "2026-07-01T09:00:00" },
  "...",
  { "dateTime": "2026-07-01T17:30:00" }
]
```

> Franjas por día: lunes–viernes = 20 (horario 08:00–18:00, última franja inicia a las 17:30), sábado = 10 (horario 08:00–13:00, última franja inicia a las 12:30), domingo/festivo = 0.

---

### `POST /api/pacientes` — Registrar paciente

```bash
curl -s -X POST http://localhost:8080/api/pacientes \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Carlos Ruiz",
    "document": "1234567",
    "phone": "3001234567",
    "email": "carlos@test.com",
    "birthDate": "1990-03-15"
  }' | jq
```

**Respuesta exitosa `201`:**
```json
{
  "id": "b2c3d4e5-f6a7-8901-bcde-f23456789012",
  "name": "Carlos Ruiz",
  "document": "1234567",
  "phone": "3001234567",
  "email": "carlos@test.com",
  "birthDate": "1990-03-15"
}
```

**Error `400` — fecha de nacimiento futura:**
```json
{ "error": "INVALID_VALUE", "message": "La fecha de nacimiento no puede ser una fecha futura" }
```

---

### `POST /api/citas` — Agendar cita

```bash
curl -s -X POST http://localhost:8080/api/citas \
  -H "Content-Type: application/json" \
  -d '{
    "patientId": "b2c3d4e5-f6a7-8901-bcde-f23456789012",
    "doctorId":  "11111111-1111-1111-1111-111111111111",
    "dateTime":  "2026-07-01T10:00:00"
  }' | jq
```

**Respuesta exitosa `201`:**
```json
{
  "id": "c3d4e5f6-a7b8-9012-cdef-345678901234",
  "patientId":  "b2c3d4e5-f6a7-8901-bcde-f23456789012",
  "doctorId":   "11111111-1111-1111-1111-111111111111",
  "dateTime":   "2026-07-01T10:00:00",
  "status":     "PROGRAMADA",
  "cancelledAt": null
}
```

**Error `400` — franja en festivo (RN-01):**
```json
{ "error": "INVALID_SLOT", "message": "No hay atencion en dias festivos" }
```

**Error `409` — franja ocupada por el médico (RN-02):**
```json
{ "error": "SLOT_NOT_AVAILABLE", "message": "El medico ya tiene una cita activa en la franja: 2026-07-01T10:00" }
```

**Error `409` — paciente ya tiene cita en esa franja (RN-04):**
```json
{ "error": "PATIENT_SLOT_CONFLICT", "message": "El paciente ya tiene una cita activa en la franja: 2026-07-01T10:00" }
```

**Error `422` — paciente bloqueado por 3 cancelaciones tardías (RN-05):**
```json
{ "error": "PATIENT_BLOCKED", "message": "El paciente tiene 3 o mas cancelaciones tardias en los ultimos 30 dias" }
```

---

### `GET /api/citas` — Listar citas con filtros

Todos los parámetros son opcionales y combinables:

```bash
# Por médico
curl -s "http://localhost:8080/api/citas?doctorId=11111111-1111-1111-1111-111111111111" | jq

# Por paciente y estado
curl -s "http://localhost:8080/api/citas?patientId=b2c3d4e5-f6a7-8901-bcde-f23456789012&status=PROGRAMADA" | jq

# Por rango de fechas
curl -s "http://localhost:8080/api/citas?from=2026-07-01T00:00:00&to=2026-07-31T23:59:59" | jq
```

**Respuesta exitosa `200`:**
```json
[
  {
    "id": "c3d4e5f6-a7b8-9012-cdef-345678901234",
    "patientId":  "b2c3d4e5-f6a7-8901-bcde-f23456789012",
    "doctorId":   "11111111-1111-1111-1111-111111111111",
    "dateTime":   "2026-07-01T10:00:00",
    "status":     "PROGRAMADA",
    "cancelledAt": null
  }
]
```

> Valores válidos para `status`: `PROGRAMADA`, `CANCELADA`, `ATENDIDA`.

---

### `PATCH /api/citas/{id}/cancelar` — Cancelar cita

```bash
curl -s -X PATCH http://localhost:8080/api/citas/c3d4e5f6-a7b8-9012-cdef-345678901234/cancelar | jq
```

**Respuesta exitosa `200`:**
```json
{
  "id":          "c3d4e5f6-a7b8-9012-cdef-345678901234",
  "patientId":   "b2c3d4e5-f6a7-8901-bcde-f23456789012",
  "doctorId":    "11111111-1111-1111-1111-111111111111",
  "dateTime":    "2026-07-01T10:00:00",
  "status":      "CANCELADA",
  "cancelledAt": "2026-06-30T12:00:00"
}
```

> Si la cancelación ocurre con menos de 2 horas de antelación, se registra automáticamente una penalización al paciente (RN-05). El campo `cancelledAt` siempre se registra.

**Error `404`:**
```json
{ "error": "APPOINTMENT_NOT_FOUND", "message": "<uuid>" }
```

---

### `PATCH /api/citas/{id}/reprogramar` — Reprogramar cita

```bash
curl -s -X PATCH http://localhost:8080/api/citas/c3d4e5f6-a7b8-9012-cdef-345678901234/reprogramar \
  -H "Content-Type: application/json" \
  -d '{ "newDateTime": "2026-07-02T11:00:00" }' | jq
```

**Respuesta exitosa `200`** (retorna la **nueva** cita):
```json
{
  "id":          "d4e5f6a7-b8c9-0123-defa-456789012345",
  "patientId":   "b2c3d4e5-f6a7-8901-bcde-f23456789012",
  "doctorId":    "11111111-1111-1111-1111-111111111111",
  "dateTime":    "2026-07-02T11:00:00",
  "status":      "PROGRAMADA",
  "cancelledAt": null
}
```

> La operación es atómica (RN-06): si la nueva franja no está disponible, la cancelación de la cita original se revierte por `@Transactional`.

**Error `409` — nueva franja ocupada:**
```json
{ "error": "SLOT_NOT_AVAILABLE", "message": "El medico ya tiene una cita activa en la franja: 2026-07-02T11:00" }
```

---

### `POST /api/citas/{id}/atendida` — Marcar como atendida

```bash
curl -s -X POST http://localhost:8080/api/citas/c3d4e5f6-a7b8-9012-cdef-345678901234/atendida | jq
```

**Respuesta exitosa `200`:**
```json
{
  "id":          "c3d4e5f6-a7b8-9012-cdef-345678901234",
  "patientId":   "b2c3d4e5-f6a7-8901-bcde-f23456789012",
  "doctorId":    "11111111-1111-1111-1111-111111111111",
  "dateTime":    "2026-07-01T10:00:00",
  "status":      "ATENDIDA",
  "cancelledAt": null
}
```

**Error `409` — cita no está en estado PROGRAMADA:**
```json
{ "error": "INVALID_STATE_TRANSITION", "message": "Solo se puede marcar como atendida una cita en estado PROGRAMADA. Estado actual: CANCELADA" }
```

---

## Reglas de negocio implementadas

### RN-01 — Franjas horarias válidas

**Regla:** Las citas solo pueden agendarse en franjas de 30 minutos dentro del horario de atención. Lunes a viernes: 08:00–18:00. Sábados: 08:00–13:00. No hay atención los domingos ni festivos colombianos.

**Implementación:** `TimeSlot` (Value Object en `domain/model/appointment/`) valida en su constructor el día de semana, el alineamiento a :00 o :30, y el rango horario. La verificación de festivos la delega `ScheduleAppointmentService` a `HolidayPort` (implementado por `InMemoryHolidayAdapter` con los 18 festivos colombianos de 2026). Si la franja es inválida se lanza `InvalidSlotException` → HTTP 400.

---

### RN-02 — Sin solapamiento de médico

**Regla:** Un médico no puede tener dos citas activas en la misma franja horaria.

**Implementación:** `ScheduleAppointmentService.schedule()` consulta `AppointmentRepositoryPort.findActiveByDoctorAndSlot()` antes de persistir. Si la lista no está vacía, lanza `SlotNotAvailableException` → HTTP 409. La franja se compara por igualdad exacta de `LocalDateTime`.

---

### RN-03 — Fecha de nacimiento no futura

**Regla:** El sistema no permite registrar pacientes con fecha de nacimiento en el futuro.

**Implementación:** El constructor de `Patient` recibe `today` como parámetro (inyectado desde `ClockPort` en `RegisterPatientService`) y lanza `InvalidValueException` si `birthDate.isAfter(today)`. El parámetro `today` hace la validación determinista en tests. `Patient.reconstruct()` omite esta validación al rehidratar desde base de datos.

---

### RN-04 — Sin solapamiento de paciente

**Regla:** Un paciente no puede tener dos citas activas en la misma franja, aunque sean con distintos médicos.

**Implementación:** `ScheduleAppointmentService.schedule()` consulta `AppointmentRepositoryPort.findActiveByPatientAndSlot()` después de verificar RN-02. Si la lista no está vacía, lanza `PatientSlotConflictException` → HTTP 409.

---

### RN-05 — Penalización y bloqueo por cancelación tardía

**Regla:** Cancelar una cita con menos de 2 horas de antelación genera una penalización. Con 3 o más penalizaciones en los últimos 30 días (ventana deslizante), el paciente queda bloqueado para agendar nuevas citas.

**Implementación:**
- `Appointment.isLateCancellation(Instant now)` calcula si `timeUntilSlot < Duration.ofHours(2)`. Exactamente 2 horas **no** es tardío.
- `CancelAppointmentService` llama a `patient.registerPenalty()` y persiste el paciente solo si es tardío.
- `Patient.isBlocked(Instant now)` cuenta las penalizaciones donde `cancelledAt >= (now − 30 días)`. Se recalcula dinámicamente; no se persiste estado "bloqueado".
- `ScheduleAppointmentService` verifica `patient.isBlocked(clock.now())` antes de agendar → `PatientBlockedException` → HTTP 422.

---

### RN-06 — Reprogramación atómica

**Regla:** Reprogramar es cancelar la cita original y crear una nueva. Si la nueva franja no está disponible, la cancelación debe revertirse.

**Implementación:** `RescheduleAppointmentService` compone `CancelAppointmentUseCase` y `ScheduleAppointmentUseCase` en secuencia. La atomicidad la garantiza `@Transactional` en `RescheduleAppointmentService.reschedule()`: si `schedule()` lanza cualquier excepción, JPA revierte el `cancel()` previo dentro de la misma transacción. La anotación vive en el servicio de aplicación (no en el controlador) porque la atomicidad es un requisito intrínseco de RN-06, independiente del adaptador de entrada.

---

## Supuestos de negocio

Los siguientes supuestos fueron definidos conscientemente durante el desarrollo y se documentan para que el evaluador pueda juzgar su pertinencia:

1. **Médicos pre-cargados:** El sistema arranca con 3 médicos sembrados vía `data.sql` con UUIDs fijos. El endpoint `POST /api/medicos` permite registrar adicionales, pero el MVP no incluye flujo de eliminación de médicos.

2. **Festivos estáticos para 2026:** `InMemoryHolidayAdapter` contiene los 18 festivos colombianos del año 2026. En producción se sustituiría por un adaptador que consulte una API pública de festivos, sin modificar el dominio ni los casos de uso (solo se registra un nuevo `@Bean HolidayPort`).

3. **Límite exacto de cancelación tardía:** Cancelar con **estrictamente menos** de 2 horas de antelación genera penalización. Cancelar exactamente con 2 horas **no** es tardío. La condición es `timeUntilSlot < 2h`, no `≤ 2h`.

4. **Bloqueo calculado dinámicamente:** El estado "bloqueado" no se persiste en base de datos ni en el objeto `Patient`. Se recalcula en cada intento de agendamiento contando penalizaciones dentro de una ventana deslizante de 30 días. Esto evita procesos batch de desbloqueo y refleja el estado real en tiempo real.

5. **Ventana de 30 días deslizante:** La ventana para contar penalizaciones es `[now − 30 días, ∞)`, no el mes calendario actual. Una penalización del día 1 del mes anterior puede quedar fuera de la ventana el día 2 del mes siguiente.

6. **Atomicidad de reprogramación en el servicio de aplicación:** La atomicidad de RN-06 (cancelar + crear nueva cita) está garantizada por `@Transactional` en `RescheduleAppointmentService.reschedule()`. Esta es una excepción justificada al principio de mantener la capa de aplicación libre de dependencias Spring: cuando la atomicidad es un invariante del caso de uso, la anotación pertenece junto al caso de uso, no en el adaptador de entrada. El servicio documenta este supuesto con un comentario explícito.

7. **Solo PROGRAMADA puede marcarse como atendida:** Una vez cancelada, una cita no es recuperable mediante este endpoint. Si el flujo de negocio requiriera "reactivar" citas, se agregaría un nuevo caso de uso sin modificar `Appointment.markAsAttended()`.

8. **Franjas de duración fija (30 min):** El sistema no soporta citas de distinta duración. Cada franja ocupa exactamente 30 minutos y no puede partirse ni extenderse.

9. **Sin autenticación ni autorización:** Todos los endpoints son públicos en este MVP. La integración con un sistema de identidad (OAuth2, JWT) se haría añadiendo un filtro en la capa de infraestructura sin tocar dominio ni aplicación.

10. **Un paciente puede tener citas con distintos médicos en la misma franja:** RN-04 bloquea al paciente solo si intenta agendar **dos citas en la misma franja exacta**. Si el paciente tiene citas con el Doctor A a las 10:00 y quiere agendar con el Doctor B a las 10:30, eso es válido.

---

## Decisiones de diseño destacadas

### Por qué `ClockPort` en vez de `Instant.now()` directo

Llamar a `Instant.now()` desde el dominio o la aplicación acoplaría el código a la hora del sistema operativo, haciendo imposible probar escenarios temporales específicos. `ClockPort` es una abstracción de un solo método (`Instant now()`) que actúa como "reloj inyectable". En tests unitarios se mockea con Mockito, y en tests de integración con `@MockBean`. Esto permite probar con precisión casos como "cancelación exactamente a 2h del slot" o "tercera penalización que bloquea al paciente", que de otro modo requerirían sleeps o manipulación del reloj del sistema.

### Por qué `Appointment.cancel()` no registra la penalización directamente

Registrar la penalización dentro de `Appointment.cancel()` violaría el **Principio de Responsabilidad Única** entre agregados: `Appointment` no debería conocer ni modificar el estado de `Patient`. La penalización la gestiona `CancelAppointmentService`, que: (1) pregunta a `Appointment` si la cancelación es tardía, (2) cancela la cita, (3) carga el `Patient` y le registra la penalización si aplica. Cada agregado mantiene su invariante sin cruzar fronteras.

### Por qué la disponibilidad no vive en `Doctor`

Calcular las franjas disponibles requiere conocer el calendario de festivos, los slots ya ocupados en base de datos, y el rango de fechas consultado. Poner esa lógica en `Doctor` lo convertiría en un objeto que necesita acceso a repositorios y puertos externos, rompiendo la pureza del dominio. `FindAvailableSlotsService` es el lugar correcto: es un caso de uso de lectura que orquesta `AppointmentRepositoryPort` (para saber qué está ocupado) y `HolidayPort` (para filtrar festivos), sin contaminar el modelo de dominio con infraestructura.

### Por qué `@Transactional` vive en `RescheduleAppointmentService` y no en el controlador

La atomicidad de RN-06 (cancelar + crear nueva cita) podría garantizarse colocando `@Transactional` en el controlador, pero eso delega una responsabilidad de negocio a la capa de infraestructura: si el caso de uso se expusiera también por mensajería, batch o cualquier otro adaptador, el desarrollador tendría que recordar añadir `@Transactional` en cada punto de entrada, y omitirlo sería un bug silencioso. Colocarla en `RescheduleAppointmentService.reschedule()` es una excepción justificada al principio de mantener la capa de aplicación libre de dependencias Spring: `@Transactional` es una anotación de infraestructura, pero cuando la atomicidad es un invariante del caso de uso, pertenece junto al caso de uso. Spring crea un proxy transaccional transparente porque el bean está registrado vía `@Bean` en `BeanConfiguration`.

### El constraint de BD como segunda línea de defensa ante concurrencia

`AppointmentRepositoryAdapter` implementa el chequeo de solapamiento de médico (RN-02) consultando en base de datos antes de insertar. Sin embargo, bajo carga concurrente, dos requests pueden pasar el chequeo simultáneamente antes de que alguno persista. Para este MVP con H2 en memoria, el escenario no es relevante, pero en producción se añadiría un índice parcial único `(doctor_id, fecha_hora) WHERE status = 'PROGRAMADA'` como segunda línea de defensa, capturando el caso de carrera y propagando la excepción de BD como `SlotNotAvailableException` desde el `GlobalExceptionHandler`, sin modificar el dominio.
