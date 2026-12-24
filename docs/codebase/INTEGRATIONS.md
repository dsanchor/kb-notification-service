# External Integrations

> Código analizado: `0e562f90eea377ca0c09e0ba40e2a824b6ec0484`
> Skill configurado: `dsanchor/knowledge-base-poc/skills/acquire-codebase-knowledge@0205208ddd355a41ddf4936838748f74047f08fa`

## Core Sections (Required)

### 1) Integration Inventory

| System | Type (API/DB/Queue/etc) | Purpose | Auth model | Criticality | Evidence |
|--------|---------------------------|---------|------------|-------------|----------|
| Cliente HTTP entrante (productor de eventos) | API REST entrante | Recibe notificaciones en `POST /api/v1/notifications` y las consulta por `GET` | Ninguna: no hay Spring Security ni filtros de autenticación en `pom.xml` ni `src/` | [TODO] | `NotificationController.java:21,29-36`; `pom.xml:7` |
| Productor de eventos de transferencias | Desconocido | Origen de `eventId`, `customerId`, `transferId` y `type` | [TODO] | [TODO] | [TODO] no identificable en el repositorio |
| Azure Blob Storage (contenedores `github-knowledge` y `graph-knowledge`); pipeline de CI, no del servicio | Almacenamiento de objetos externo (escritura desde CI) | Publicación de documentos de conocimiento al hacer push a `main` | OIDC con `azure/login@v2`; cuenta y cliente vía variables de repositorio, sin valores versionados | [TODO] | `.github/workflows/publish-codebase-docs.yml:14,32-33,43-48,58,121` |

Búsqueda sin coincidencias en `src/` y `pom.xml` para clientes HTTP salientes (`RestTemplate`, `WebClient`, `HttpClient`, `FeignClient`), colas y mensajería: no hay integraciones salientes ni colas en el código.

Pipeline de publicación (no forma parte del servicio): publica solo ARCHITECTURE, CONVENTIONS, INTEGRATIONS, STACK y STRUCTURE (`.github/workflows/publish-codebase-docs.yml:59-65`); TESTING y CONCERNS no se publican. [ASK USER] ¿Es intencional esta lista?

### 2) Data Stores

| Store | Role | Access layer | Key risk | Evidence |
|-------|------|--------------|----------|----------|
| H2 en fichero `./data/notification-service` | Almacén de `notification_requests` | Spring Data JPA (`NotificationRepository.java:7`) | Fichero local relativo al directorio de trabajo; sin configuración de perfiles ni de producción | `application.properties:3`; `pom.xml:10` (scope `runtime`) |
| H2 en memoria `notifications-test` | Base de datos de los tests | Contexto `@SpringBootTest` | Ninguno relevante; se descarta al terminar | `NotificationServiceTest.java:12` |

Esquema de la tabla: entidad `Notification` mapeada a `notification_requests` (`Notification.java:12`). Columnas: `eventId` (PK, 80), `customerId` (40, no nulo), `transferId` (40, no nulo), `type` y `status` (enum como texto, no nulos), `receivedAt` (no nulo) (`Notification.java:16-21`). Creación del esquema: `spring.jpa.hibernate.ddl-auto=update` (`application.properties:4`).

Consola H2 o acceso de administración: [TODO] no está configurada (`spring.h2.console` no aparece en `application.properties`).

### 3) Secrets and Credentials Handling

- Credential sources: ninguna. `application.properties` no define usuario ni contraseña de base de datos; Spring usa los valores por defecto de H2.
- Hardcoding checks: no se encontraron credenciales en `src/` ni en `application.properties`.
- Rotation or lifecycle notes: no aplica en el código actual. [TODO] confirmar si la base de datos de producción tendrá credenciales propias.
- Pipeline de publicación: autenticación OIDC (`id-token: write`, `publish-codebase-docs.yml:14`; `azure/login@v2`, `:43-48`); el fichero no referencia secretos.

### 4) Reliability and Failure Behavior

- Retry/backoff behavior: none (no hay llamadas salientes).
- Timeout policy: ninguna configurada. No hay `server.tomcat.*` ni `spring.datasource.hikari.*` en `application.properties`.
- Circuit-breaker or fallback behavior: none.
- Manejo de duplicados: el reenvío con el mismo `eventId` y los mismos datos devuelve la notificación existente (`NotificationService.java:18-25`); con datos distintos responde `409 CONFLICT` (`NotificationService.java:23`). Concurrencia sobre el mismo `eventId`: [TODO] no probada.

### 5) Observability for Integrations

- Logging around external calls: no (no hay llamadas salientes ni logging en `src/`).
- Metrics/tracing coverage: no. No hay `spring-boot-starter-actuator` en `pom.xml`, ni exportadores de métricas ni de trazas.
- Missing visibility gaps: [TODO] no hay endpoints de salud ni métricas; no hay logs de la aplicación en el código.

### 6) Evidence

- `src/main/java/com/example/bank/notification/api/NotificationController.java:21,29-36`
- `src/main/java/com/example/bank/notification/repository/NotificationRepository.java:7-8`
- `src/main/java/com/example/bank/notification/domain/Notification.java:11-21`
- `src/main/resources/application.properties:1-5`
- `src/test/java/com/example/bank/notification/NotificationServiceTest.java:12`
- `pom.xml:7-11` (dependencias de base de datos y web; ausencia de actuator y security)
- `.github/workflows/publish-codebase-docs.yml:14,32-33,43-48,58-65,121`

## Extended Sections (Optional)

No se añaden secciones opcionales.
