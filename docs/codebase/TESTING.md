# Testing Patterns

> Código analizado: `cba355330d38d7e8a7ff56c33dbf1a275983908c`
> Skill configurado: `dsanchor/knowledge-base-poc/skills/acquire-codebase-knowledge@0205208ddd355a41ddf4936838748f74047f08fa`
> Nota: los comandos de test **no se ejecutaron** en esta ejecución: el comando Maven fue denegado por el entorno. El resultado de los tests es [TODO].

## Core Sections (Required)

### 1) Test Stack and Commands

- Primary test framework: JUnit 5 (Jupiter), incluido en `spring-boot-starter-test` (`pom.xml:11`; import `org.junit.jupiter.api.Test` en `NotificationServiceTest.java:7`). Versión resuelta: [TODO].
- Assertion/mocking tools: AssertJ (`NotificationServiceTest.java:3-4`). No hay mocks en el código de test.
- Commands (no ejecutados):

```bash
mvn test                                   # [TODO] ejecutar todos los tests
mvn -Dtest=NotificationServiceTest test    # [TODO] test unitario/integración concreto
# Integración/E2E: [TODO] no hay suite separada
# Cobertura: [TODO] no hay plugin de cobertura en pom.xml
```

### 2) Test Layout

- Test file placement pattern: `src/test/java/` en el mismo paquete que la producción (`NotificationServiceTest.java:1`, paquete `com.example.bank.notification`).
- Naming convention: `<Clase>Test.java`. Existe un único fichero de test.
- Setup files and where they run: no hay `application-test.properties` ni `@TestConfiguration`. La configuración de test se pasa inline en la anotación (`NotificationServiceTest.java:12`: `properties = "spring.datasource.url=jdbc:h2:mem:notifications-test;DB_CLOSE_DELAY=-1"`).

### 3) Test Scope Matrix

| Scope | Covered? | Typical target | Notes |
|-------|----------|----------------|-------|
| Unit | No | `NotificationService` sin contexto Spring | No hay tests unitarios; el único test levanta el contexto completo |
| Integration | Sí, parcial | `NotificationService` + JPA + H2 en memoria (`NotificationServiceTest.java:12-14`) | Cubre idempotencia y conflicto (`NotificationServiceTest.java:15-22`) |
| E2E / API | No | `NotificationController` por HTTP (`MockMvc` o `TestRestTemplate`) | Sin tests de controlador ni de validación de `NotificationRequest` |

### 4) Mocking and Isolation Strategy

- Main mocking approach: ninguno. Se usan dependencias reales: JPA y H2 en memoria (`NotificationServiceTest.java:12`).
- Isolation guarantees: el test no reinicia la base de datos entre métodos. `DB_CLOSE_DELAY=-1` mantiene la base viva durante la JVM (`NotificationServiceTest.java:12`) y no hay `@Transactional` ni `@DirtiesContext` en el test. Por tanto, el estado persiste entre tests si se añaden más (`T1-completed` se inserta en el test actual; un segundo test podría verse afectado).
- Common failure mode in tests: el orden de ejecución y el estado compartido en la base en memoria. [TODO] verificar con más tests.

### 5) Coverage and Quality Signals

- Coverage tool + threshold: NINGUNO. No hay JaCoCo ni umbral en `pom.xml`.
- Current reported coverage: [TODO] no medido.
- Known gaps/flaky areas:
  - `TRANSFER_REJECTED` no se prueba (`Notification.java:14` define el valor; el test solo usa `TRANSFER_COMPLETED`, `NotificationServiceTest.java:17-20`).
  - `GET /{eventId}` (`NotificationService.java:30-34`, responde 404 si no existe) no tiene test.
  - La validación de `NotificationRequest` (`NotificationController.java:23-26`) no tiene test.
  - El conflicto por `transferId` o `type` distinto no está cubierto; solo se prueba cambio de `customerId` (`NotificationServiceTest.java:20`).
  - Concurrencia sobre el mismo `eventId`: no probada.

### 6) Evidence

- `pom.xml:11` (`spring-boot-starter-test`)
- `src/test/java/com/example/bank/notification/NotificationServiceTest.java:1-23`
- `src/main/resources/application.properties:3` (base de datos de producción; el test la sustituye)
- Scan: "PERFORMANCE & TESTING" (no se detectan configuraciones de rendimiento ni de carga)

## Extended Sections (Optional)

No se añaden secciones opcionales.
