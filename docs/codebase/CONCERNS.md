# Codebase Concerns

> Código analizado: `0e562f90eea377ca0c09e0ba40e2a824b6ec0484`
> Skill configurado: `dsanchor/knowledge-base-poc/skills/acquire-codebase-knowledge@0205208ddd355a41ddf4936838748f74047f08fa`
> Nota: las severidades son valoraciones estáticas a partir del código; no se han verificado con pruebas ni tráfico real.

## Core Sections (Required)

### 1) Top Risks (Prioritized)

| Severity | Concern | Evidence | Impact | Suggested action |
|----------|---------|----------|--------|------------------|
| high | Sin autenticación ni autorización en los endpoints; `GET ?customerId=` devuelve notificaciones de cualquier cliente indicado | `NotificationController.java:33-36`; `pom.xml:7-11` (sin Spring Security) | Cualquier llamador que conozca un `customerId` puede leer sus notificaciones | [ASK USER] confirmar si la autenticación la aplica un componente externo; si no, añadir control de acceso |
| med | Entidad JPA devuelta directamente como respuesta HTTP | `NotificationController.java:30,34,36`; `domain/Notification.java:11` | Cambios en la entidad alteran el contrato de la API; los campos se exponen sin filtrado | Introducir DTO de respuesta si el contrato debe ser estable |
| med | Idempotencia no atómica: `findById` seguido de `save` sin bloqueo ni manejo de duplicados | `service/NotificationService.java:18,27` | Dos peticiones simultáneas con el mismo `eventId` pueden competir; el resultado (conflicto, error o sobrescritura) no está verificado | [TODO] probar con peticiones concurrentes; considerar restricción única y captura de la excepción de duplicado |
| med | Sin paginación en el listado por cliente | `NotificationController.java:35-36`; `NotificationRepository.java:8` (devuelve `List`) | Un cliente con muchas notificaciones produce respuestas grandes sin límite | [ASK USER] confirmar volumen esperado; añadir `Pageable` si aplica |
| med | Esquema gestionado con `ddl-auto=update` sobre H2 de fichero | `src/main/resources/application.properties:3-4` | Cambios de entidad se aplican en silencio; no hay migraciones versionadas ni control de datos en producción | Adoptar migraciones (p. ej. Flyway) antes de un despliegue real; [ASK USER] confirmar base de datos de producción |
| low | Longitudes y patrones duplicados entre DTO y entidad | `NotificationController.java:23-25` (`{1,80}`, `{1,40}`); `domain/Notification.java:16-18` (`length = 80`, `length = 40`) | Un cambio en una capa sin la otra provoca rechazos o errores de base de datos | Centralizar constantes |
| low | Sin `.gitignore`: el fichero H2 de ejecución (`./data/`) no está excluido de Git | `git ls-files` (ningún `.gitignore`); `src/main/resources/application.properties:3` | El fichero de base de datos generado al ejecutar el servicio puede añadirse por error a un commit | Añadir `.gitignore` que excluya `data/` y `target/` |

### 2) Technical Debt

| Debt item | Why it exists | Where | Risk if ignored | Suggested fix |
|-----------|---------------|-------|-----------------|---------------|
| Servicio que lanza `ResponseStatusException` | Mezcla de reglas de negocio y códigos HTTP en la capa de servicio | `service/NotificationService.java:23,33` | El servicio no se reutiliza fuera de HTTP; las pruebas dependen de tipos web | Lanzar excepciones de dominio y traducirlas en un `@ControllerAdvice` |
| Entidad con constructor protegido y sin setters, sin inmutabilidad real | Requisito de JPA (`protected Notification() {}`, `domain/Notification.java:23`) | `domain/Notification.java:16-21` | Campos no `final`; el estado depende de la construcción | Aceptable tal cual; documentar la intención |
| `Instant.now()` llamado dentro de la entidad | Sin reloj inyectable | `domain/Notification.java:26` | Difícil de probar de forma determinista; el test no verifica `receivedAt` | Inyectar un `Clock` si se necesitan pruebas de tiempo |
| Puerto y ruta de base de datos fijos | Valores directos en configuración | `application.properties:2-3` (`8104`, `./data/notification-service`) | Difícil de desplegar en varios entornos sin cambiar el fichero | Externalizar en variables o perfiles; [TODO] confirmar requisitos de despliegue |

Búsqueda de `TODO`, `FIXME` y `HACK` en `src/` (producción y tests): sin coincidencias. El scan reportó coincidencias solo en `.github/skills/`, que no es código del servicio.

### 3) Security Concerns

| Risk | OWASP category (if applicable) | Evidence | Current mitigation | Gap |
|------|--------------------------------|----------|--------------------|-----|
| Lectura de notificaciones de otro cliente sin comprobación de propiedad | A01 Broken Access Control | `NotificationController.java:35-36` (`@RequestParam String customerId`) | Ninguna en el código | Sin autenticación ni comprobación de que el llamador es ese cliente |
| Acceso a notificación por `eventId` sin autorización | A01 Broken Access Control | `NotificationController.java:33-34` | Ninguna | `eventId` puede ser adivinable si sigue un patrón (p. ej. `T1-completed` en el test, `NotificationServiceTest.java:17`); [TODO] confirmar el formato real |
| Validación incompleta de parámetros de consulta | A03 Injection (bajo riesgo: JPA parametriza) | `NotificationController.java:33-36` | `@Pattern` solo en el cuerpo de `POST` (`NotificationController.java:23-25`) | `eventId` y `customerId` de las consultas no tienen longitud ni patrón |
| Mensajes de error y formato de respuesta de Spring | A05 Security Misconfiguration | `NotificationService.java:23,33` (mensajes fijos) | Mensajes fijos en las excepciones de negocio | Errores de validación usan el manejo por defecto de Spring: [TODO] confirmar qué campos expone en la respuesta |
| Base de datos de fichero sin credenciales ni cifrado configurados | A02 Cryptographic Failures / A05 | `application.properties:3` (sin usuario ni contraseña) | Ninguna explícita | [TODO] confirmar si producción usará otra base de datos con credenciales gestionadas |

No hay Dependabot, Snyk, SECURITY.md ni escaneo de dependencias en el repositorio (scan: "SECURITY & COMPLIANCE", sin coincidencias).

### 4) Performance and Scaling Concerns

| Concern | Evidence | Current symptom | Scaling risk | Suggested improvement |
|---------|----------|-----------------|-------------|-----------------------|
| Listado sin límite | `NotificationController.java:35-36`; `NotificationRepository.java:8` | Respuesta de tamaño no acotado | Crecimiento de latencia y memoria por cliente | Paginación con `Pageable` |
| H2 de fichero como almacén | `application.properties:3`; `pom.xml:10` (scope `runtime`) | Base embebida en el mismo proceso | Escritura concurrente limitada; no hay réplicas ni pool configurado | [TODO] medir; evaluar base de datos externa para producción |
| Dos consultas por petición de alta | `NotificationService.java:18,27` | `findById` seguido de `save`; con `eventId` asignado, Spring Data JPA usa `merge` en lugar de `persist` (comportamiento del framework, no verificado con logs SQL) | Más carga por petición | [TODO] verificar con logs SQL; restricción única y manejo de duplicados |
| Sin pool ni timeouts configurados | `application.properties:1-5` | Valores por defecto de Spring Boot | Comportamiento no ajustado bajo carga | [TODO] definir configuración de Hikari y Tomcat |

### 5) Fragile/High-Churn Areas

| Area | Why fragile | Churn signal | Safe change strategy |
|------|-------------|-------------|----------------------|
| `service/NotificationService.java` | Contiene toda la lógica de idempotencia y de conflicto (`NotificationService.java:17-27`) | Churn no medible: el clon disponible tiene un único commit (`0e562f9`) | Cubrir con tests antes de cambiar la lógica de conflicto; el test actual solo prueba un caso (`NotificationServiceTest.java:15-22`) |
| `domain/Notification.java` | Entidad usada en API, persistencia y servicio; sus longitudes se repiten en el controlador | Churn no disponible | Cambiar tamaños en las dos capas a la vez; añadir migración si el esquema ya tiene datos |
| `api/NotificationController.java` | Contrato HTTP completo y validación | Churn no disponible | Cualquier cambio de respuesta es un cambio de contrato: [ASK USER] confirmar consumidores |

Churn: el scan muestra todos los ficheros con un solo cambio (`git log`), por lo que no hay historial para identificar zonas de cambio frecuente.

### 6) `[ASK USER]` Questions

1. [ASK USER] ¿La autenticación y la autorización de `GET /api/v1/notifications` las aplica un componente externo (gateway, proxy) o deben implementarse en este servicio?
2. [ASK USER] ¿Es intencional devolver la entidad `Notification` directamente, o se requiere un contrato de respuesta estable (DTO)?
3. [ASK USER] ¿Cuál es el volumen esperado de notificaciones por cliente, y se necesita paginación en el listado?
4. [ASK USER] ¿Puede llegar el mismo `eventId` en peticiones concurrentes? Si es así, ¿qué respuesta se espera (idempotente, conflicto o error)?
5. [ASK USER] ¿Qué base de datos se usará en producción? ¿Se mantiene `ddl-auto=update` o se adoptarán migraciones?
6. [ASK USER] ¿El comportamiento debe depender de `type` (`TRANSFER_COMPLETED` o `TRANSFER_REJECTED`)? Hoy el código solo lo usa para detectar conflictos (`NotificationService.java:21-22`).
7. [ASK USER] ¿Qué sistema produce los eventos y en qué formato? El repositorio no contiene esa integración.
8. [ASK USER] ¿Qué formato tienen los `eventId` reales? El test usa `T1-completed` (`NotificationServiceTest.java:17`), que cumple el patrón del DTO (`NotificationController.java:23`); confirmar si ese patrón es el esperado en producción.

### 7) Evidence

- Scan: "CODE METRICS" (33 ficheros escaneados, 887 líneas; incluye `.github/skills/` sin rastrear y el scan temporal), "HIGH-CHURN FILES" (un único commit), "TODO / FIXME / HACK" (sin coincidencias en `src/`), "SECURITY & COMPLIANCE" (sin configuraciones)
- `src/main/java/com/example/bank/notification/api/NotificationController.java:23-36`
- `src/main/java/com/example/bank/notification/service/NotificationService.java:17-39`
- `src/main/java/com/example/bank/notification/repository/NotificationRepository.java:8`
- `src/main/java/com/example/bank/notification/domain/Notification.java:11-27`
- `src/main/resources/application.properties:1-5`
- `src/test/java/com/example/bank/notification/NotificationServiceTest.java:12-22`
- `pom.xml:7-11`

## Extended Sections (Optional)

No se añaden secciones opcionales.
