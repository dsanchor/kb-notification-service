# Codebase Structure

> Código analizado: `cba355330d38d7e8a7ff56c33dbf1a275983908c`
> Skill configurado: `dsanchor/knowledge-base-poc/skills/acquire-codebase-knowledge@0205208ddd355a41ddf4936838748f74047f08fa`
> Nota: el directorio `.github/skills/` está sin rastrear (`git status`): lo instala el propio workflow para esta ejecución y no forma parte del código del servicio.

## Core Sections (Required)

### 1) Top-Level Map

| Path | Purpose | Evidence |
|------|---------|----------|
| `pom.xml` | Build Maven y dependencias (Spring Boot 3.4.3, Java 17) | `pom.xml:3,5` |
| `src/main/java/` | Código de producción del servicio (paquete raíz `com.example.bank.notification`) | `git ls-files` |
| `src/main/resources/` | Configuración de la aplicación | `src/main/resources/application.properties` |
| `src/test/java/` | Tests (único fichero) | `src/test/java/com/example/bank/notification/NotificationServiceTest.java` |
| `.github/workflows/` | Workflow `generate-codebase-knowledge` (genera esta documentación; no forma parte del servicio) | `.github/workflows/generate-codebase-knowledge.md` |
| `.github/workflows/publish-codebase-docs.yml` | Workflow que publica en Azure Blob cinco documentos de `docs/codebase/` y `docs/graph/RELATIONSHIPS.md` al hacer push a `main`; no forma parte del servicio | `.github/workflows/publish-codebase-docs.yml:3-10,59-65,119` |
| `.github/aw/actions-lock.json` | Lock de acciones del workflow gh-aw | `.github/aw/actions-lock.json` |
| `.gitattributes` | Marca `.github/workflows/*.lock.yml` como generado | `.gitattributes:1` |
| `docs/codebase/` | Documentación generada (estos documentos) | `mkdir -p docs/codebase` en `.github/workflows/generate-codebase-knowledge.md:17` |
| `.github/skills/` | Skill instalado en la ejecución (sin rastrear) | `git status`; `.github/workflows/generate-codebase-knowledge.md:12` |

No existen `README`, `Dockerfile`, `docker-compose*`, `mvnw`, `.mvn/`, `.gitignore` ni `.editorconfig` en el repositorio rastreado (`git ls-files`; búsqueda por glob sin coincidencias).

### 2) Entry Points

- Main runtime entry: `src/main/java/com/example/bank/notification/NotificationApplication.java:7-8` (`@SpringBootApplication` y `main`).
- Secondary entry points (worker/cli/jobs): NONE. No hay `@Scheduled`, listeners ni comandos CLI en `src/`.
- How entry is selected (script/config): `spring-boot-maven-plugin` en `pom.xml:13` y la clase `main`; no hay `Main-Class` ni `start-class` explícito. Ejecución concreta: [TODO] (no se ejecutó Maven).

### 3) Module Boundaries

Los paquetes siguen una organización por capas bajo `com.example.bank.notification`:

| Boundary | What belongs here | What must not be here |
|----------|-------------------|------------------------|
| `api/` (`NotificationController.java`) | Endpoints REST, DTO de petición (`NotificationRequest`, líneas 23-26) | Lógica de negocio o acceso a repositorio |
| `service/` (`NotificationService.java`) | Reglas de idempotencia y consultas, transacciones (`@Transactional`) | Códigos HTTP por convención, pero lanza `ResponseStatusException` con estados HTTP (líneas 23, 33): ver `CONCERNS.md` |
| `repository/` (`NotificationRepository.java`) | Interfaz Spring Data `JpaRepository<Notification, String>` y consulta derivada (línea 8) | Lógica de negocio |
| `domain/` (`Notification.java`) | Entidad JPA `notification_requests` y enums `Type`, `Status` | Lógica de HTTP o de persistencia de consultas |

Solo hay una clase de aplicación, un controlador, un servicio, una entidad, un repositorio y un test: no hay más módulos.

### 4) Naming and Organization Rules

- File naming pattern: PascalCase igual al nombre de la clase pública (p. ej. `NotificationService.java`); todos los `.java` cumplen esta regla.
- Directory organization pattern: por capa técnica (`api`, `service`, `repository`, `domain`) dentro de un paquete raíz de dominio (`notification`). Evidencia: rutas de `git ls-files`.
- Import aliasing or path conventions: no hay alias de imports; todos los imports son de paquete completo.
- Tests: el test vive en el paquete raíz `com.example.bank.notification` (`NotificationServiceTest.java:1`), no en subpaquetes espejo de cada capa.

### 5) Evidence

- `git ls-files` (lista completa de 20 ficheros rastreados)
- `pom.xml:3,5,13`
- `src/main/java/com/example/bank/notification/NotificationApplication.java:7-8`
- `src/main/java/com/example/bank/notification/api/NotificationController.java:20-21`
- `src/main/java/com/example/bank/notification/service/NotificationService.java:11-12`
- `src/main/java/com/example/bank/notification/repository/NotificationRepository.java:7`
- `src/main/java/com/example/bank/notification/domain/Notification.java:11-13`
- `src/main/resources/application.properties:1-5`
- `src/test/java/com/example/bank/notification/NotificationServiceTest.java:1,12`

## Extended Sections (Optional)

No se añaden secciones opcionales: la estructura cabe completa en las secciones obligatorias.
