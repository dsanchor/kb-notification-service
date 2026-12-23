# Coding Conventions

> Código analizado: `b7e16af8778445ac17ebb91c7f2f1b41b4e64410`
> Skill configurado: `dsanchor/knowledge-base-poc/skills/acquire-codebase-knowledge@0205208ddd355a41ddf4936838748f74047f08fa`

## Core Sections (Required)

### 1) Naming Rules

| Item | Rule | Example | Evidence |
|------|------|---------|----------|
| Files | PascalCase, igual al nombre de la clase pública | `NotificationService.java` | `src/main/java/com/example/bank/notification/service/NotificationService.java` |
| Paquetes | minúsculas, por capa técnica bajo `com.example.bank.notification` | `api`, `service`, `repository`, `domain` | `git ls-files` |
| Clases / tipos | PascalCase; los enums usan constantes en mayúsculas | `Notification.Type.TRANSFER_COMPLETED` | `Notification.java:14-15` |
| Métodos / campos | camelCase | `forCustomer`, `findByCustomerIdOrderByReceivedAtDesc`, `receivedAt` | `NotificationService.java:37`; `NotificationRepository.java:8`; `Notification.java:21` |
| Constantes / propiedades | propiedades en minúsculas con puntos | `spring.jpa.open-in-view` | `application.properties:1-5` |
| Rutas REST | minúsculas, separadas por guion, con versión en la ruta | `/api/v1/notifications` | `NotificationController.java:21` |

### 2) Formatting and Linting

- Formatter: NINGUNO configurado. No hay `.editorconfig`, `.prettierrc`, `google-java-format` ni plugin de formato en `pom.xml`.
- Linter: NINGUNO configurado. No hay Checkstyle, PMD, SpotBugs ni Error Prone en `pom.xml`.
- Most relevant enforced rules: ninguna enforced por herramienta. Las reglas observables son de estilo del código: una clase por fichero, imports explícitos (sin `*`), `record` para DTO (`NotificationController.java:23-26`).
- Run commands: NONE. [TODO] confirmar si el equipo quiere añadir formato o lint.

Estilo observable de formato: los métodos cortos se escriben en una línea (`NotificationController.java:28`, `Notification.java:23`), y los bloques de varias líneas usan sangría de 4 espacios. [TODO] confirmar si es intencional o casual.

### 3) Import and Module Conventions

- Import grouping/order: estáticos primero (`NotificationServiceTest.java:3-4`), luego paquete propio (`com.example.bank...`), luego terceros en orden alfabético (`jakarta.*`, `java.*`, `org.*`). Se observa en todos los ficheros; no está impuesto por herramienta.
- Alias vs relative import policy: no aplica; no hay alias de rutas ni imports relativos en Java.
- Public exports/barrel policy: no aplica en Java. Cada clase pública vive en su propio fichero.

### 4) Error and Logging Conventions

- Error strategy by layer:
  - Validación de la petición: anotaciones Bean Validation en `NotificationRequest` (`NotificationController.java:23-26`) activadas por `@Valid` (línea 30).
  - Errores de negocio: `ResponseStatusException` lanzada desde el servicio (`NotificationService.java:23` con `CONFLICT`; `NotificationService.java:33` con `NOT_FOUND`).
  - No hay `@ControllerAdvice` ni `@ExceptionHandler` en `src/` (búsqueda sin coincidencias). Los errores de validación siguen el manejo por defecto de Spring [TODO] confirmar el formato de respuesta real.
- Logging style and required context fields: NINGUNO. No hay `Logger`, `@Slf4j` ni llamadas a `System.out` en `src/`.
- Sensitive-data redaction rules: NINGUNO definido. Como no hay logs, no hay reglas de redacción en el código.

### 5) Testing Conventions

- Test file naming/location rule: `*Test.java` en `src/test/java/`, en el mismo paquete raíz que la producción (`NotificationServiceTest.java:1`).
- Mocking strategy norm: no hay mocks en el test. Usa contexto Spring completo (`@SpringBootTest`, `NotificationServiceTest.java:12`) y base H2 en memoria (`jdbc:h2:mem:notifications-test`, línea 12).
- Coverage expectation: [TODO] no hay umbral de cobertura configurado (ver `TESTING.md`).

### 6) Evidence

- `src/main/java/com/example/bank/notification/api/NotificationController.java:20-36`
- `src/main/java/com/example/bank/notification/service/NotificationService.java:11-39`
- `src/main/java/com/example/bank/notification/domain/Notification.java:11-34`
- `src/main/resources/application.properties:1-5`
- `src/test/java/com/example/bank/notification/NotificationServiceTest.java:1-23`
- `pom.xml` (ausencia de plugins de formato o lint)

## Extended Sections (Optional)

No se añaden secciones opcionales.
