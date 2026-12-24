# Architecture

> Código analizado: `cba355330d38d7e8a7ff56c33dbf1a275983908c`
> Skill configurado: `dsanchor/knowledge-base-poc/skills/acquire-codebase-knowledge@0205208ddd355a41ddf4936838748f74047f08fa`

## Core Sections (Required)

### 1) Architectural Style

- Primary style: capas (API REST → servicio → repositorio → entidad), organizado por paquete técnico.
- Why this classification: existen los paquetes `api/`, `service/`, `repository/` y `domain/` (`src/main/java/com/example/bank/notification/`), y cada clase depende solo de la capa inferior: el controlador usa `NotificationService` (`NotificationController.java:4,27`), el servicio usa `NotificationRepository` (`NotificationService.java:4,13`) y el repositorio usa la entidad `Notification` (`NotificationRepository.java:3,7`).
- Primary constraints:
  - Persistencia en H2 de fichero con `ddl-auto=update` (`application.properties:3-4`): el esquema se evoluciona automáticamente, sin migraciones versionadas.
  - Idempotencia por `eventId`, que es la clave primaria de la entidad (`Notification.java:16`) y se comprueba en el servicio (`NotificationService.java:18-26`).
  - `open-in-view=false` (`application.properties:5`): no hay sesión JPA abierta durante la respuesta web; la entidad no tiene relaciones, así que no hay carga perezosa que resolver en la capa web.

### 2) System Flow

```text
HTTP POST /api/v1/notifications -> NotificationController.accept (validación @Valid)
  -> NotificationService.accept (@Transactional: findById, comparación, save)
  -> NotificationRepository (JpaRepository<Notification, String>)
  -> tabla notification_requests (H2 de fichero) -> respuesta 202 con la entidad
```

1. La petición entra en `NotificationController.accept` (`NotificationController.java:29-31`), con `@Valid` sobre `NotificationRequest` (patrones y `@NotBlank`, líneas 23-26).
2. El controlador delega en `NotificationService.accept(...)` (`NotificationController.java:31`).
3. El servicio busca por `eventId` (`NotificationService.java:18`). Si existe y coinciden `customerId`, `transferId` y `type`, devuelve la existente (líneas 19-25); si no coinciden, lanza `ResponseStatusException` `CONFLICT` (líneas 21-23).
4. Si no existe, crea `new Notification(...)` con `status = ACCEPTED` y `receivedAt = Instant.now()` (`Notification.java:24-26`) y lo guarda (`NotificationService.java:27`).
5. Las consultas `GET /{eventId}` y `GET ?customerId=` pasan por `NotificationService.get` y `forCustomer` (`NotificationService.java:30-39`), ésta última con `findByCustomerIdOrderByReceivedAtDesc` (`NotificationRepository.java:8`).
6. La respuesta de `accept` es `202 Accepted` (`NotificationController.java:29`) y la de consultas es el cuerpo JSON de la entidad.

### 3) Layer/Module Responsibilities

| Layer or module | Owns | Must not own | Evidence |
|-----------------|------|--------------|----------|
| `api` (`NotificationController`) | Mapeo de rutas `/api/v1/notifications`, validación de la petición, códigos de respuesta (202) | Reglas de idempotencia o acceso a `NotificationRepository` | `NotificationController.java:20-36` |
| `service` (`NotificationService`) | Idempotencia por `eventId`, detección de conflictos, transacciones | Mapeo HTTP de la petición; sin embargo lanza `ResponseStatusException` (líneas 23, 33) | `NotificationService.java:11-39` |
| `repository` (`NotificationRepository`) | Operaciones CRUD vía Spring Data y consulta `findByCustomerIdOrderByReceivedAtDesc` | Reglas de negocio | `NotificationRepository.java:7-8` |
| `domain` (`Notification`) | Entidad `notification_requests`, enums `Type` (`TRANSFER_COMPLETED`, `TRANSFER_REJECTED`) y `Status` (`ACCEPTED`) | Lógica de transporte | `Notification.java:11-15` |
| Bootstrap (`NotificationApplication`) | Arranque de Spring Boot y escaneo de componentes | Lógica de negocio | `NotificationApplication.java:6-8` |

Nota: el enum `Type` incluye `TRANSFER_REJECTED`, pero el único test (`NotificationServiceTest.java:17-20`) solo ejercita `TRANSFER_COMPLETED`. No hay código que distinga el comportamiento según el tipo; la comparación de `type` solo sirve para detectar conflictos (`NotificationService.java:21-22`).

### 4) Reused Patterns

| Pattern | Where found | Why it exists |
|---------|-------------|---------------|
| Repository (Spring Data) | `NotificationRepository.java:7` extiende `JpaRepository<Notification, String>` | Acceso a datos sin implementación manual |
| Inyección por constructor | `NotificationController.java:28`, `NotificationService.java:14` | Dependencias explícitas y `final` |
| Idempotencia por clave natural | `NotificationService.java:17-27`; clave `eventId` en `Notification.java:16` | Reenvíos del mismo evento no crean duplicados |
| Transacciones declarativas | `@Transactional` en `NotificationService.java:16`; `@Transactional(readOnly = true)` en líneas 30 y 36 | Atomicidad de la comprobación y el guardado; lecturas marcadas como de solo lectura |
| Entidad sin setters | `Notification.java:16-21`: campos privados no `final`, sin setters públicos (solo getters, líneas 28-33) | Los datos se fijan en la construcción, aunque no hay garantía técnica de inmutabilidad |
| Records para DTO de entrada | `NotificationController.java:23-26` (`record NotificationRequest`) | Petición inmutable con validación declarativa |

### 5) Known Architectural Risks

- **Entidad expuesta como respuesta**: `Notification` se devuelve directamente desde el controlador (`NotificationController.java:30,34,36`), acoplando el contrato HTTP al modelo de persistencia. Impacto: cualquier cambio en la entidad cambia la API. Esta decisión no está documentada: [ASK USER] ¿es intencional?
- **Acoplamiento de servicio con HTTP**: `NotificationService` lanza `ResponseStatusException` (`NotificationService.java:23,33`). Impacto: el servicio no se puede reutilizar fuera del contexto web sin cambiar el manejo de errores.
- **Idempotencia no atómica bajo concurrencia**: el flujo es `findById` seguido de `save` (`NotificationService.java:18,27`) con `@Transactional` pero sin bloqueo ni manejo de la excepción de clave duplicada. Dos peticiones simultáneas con el mismo `eventId` pueden competir; el resultado exacto depende del aislamiento de la base de datos ([TODO] no verificado con pruebas de concurrencia).
- **Esquema gestionado por Hibernate**: `ddl-auto=update` (`application.properties:4`) aplica cambios automáticamente, sin historial de migraciones. Impacto: cambios incompatibles de la entidad pueden alterar la tabla en silencio.
- **Sin integraciones salientes ni colas**: no hay llamadas HTTP salientes, colas ni eventos en `src/` (búsqueda sin coincidencias). El servicio solo recibe y consulta; el productor de los eventos [TODO] no se puede identificar en el repositorio.

### 6) Evidence

- `src/main/java/com/example/bank/notification/NotificationApplication.java:6-8`
- `src/main/java/com/example/bank/notification/api/NotificationController.java:20-36`
- `src/main/java/com/example/bank/notification/service/NotificationService.java:11-39`
- `src/main/java/com/example/bank/notification/repository/NotificationRepository.java:7-8`
- `src/main/java/com/example/bank/notification/domain/Notification.java:11-34`
- `src/main/resources/application.properties:3-5`
- `src/test/java/com/example/bank/notification/NotificationServiceTest.java:15-22`

## Extended Sections (Optional)

No se añaden secciones opcionales. El flujo completo cabe en un solo camino de petición.
