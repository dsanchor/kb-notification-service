# Technology Stack

> Código analizado: `cba355330d38d7e8a7ff56c33dbf1a275983908c` (`git rev-parse HEAD`)
> Skill configurado: `dsanchor/knowledge-base-poc/skills/acquire-codebase-knowledge@0205208ddd355a41ddf4936838748f74047f08fa`
> Nota: Maven no se ejecutó en esta ejecución (el comando fue denegado por el entorno); las versiones resueltas son [TODO].

## Core Sections (Required)

### 1) Runtime Summary

| Area | Value | Evidence |
|------|-------|----------|
| Primary language | Java | `pom.xml:5`, `src/main/java/` |
| Runtime + version | JDK 17 declarado (`java.version`); JDK de ejecución real [TODO] | `pom.xml:5` |
| Package manager | Maven; no hay wrapper `mvnw` ni `.mvn/` versionados | `pom.xml`; `git ls-files` (sin `mvnw`/`.mvn`) |
| Module/build system | Maven, padre `spring-boot-starter-parent` 3.4.3, plugin `spring-boot-maven-plugin` | `pom.xml:3`, `pom.xml:13` |

Artefacto: `com.example.bank:notification-service:1.0.0-SNAPSHOT` (`pom.xml:4`).

### 2) Production Frameworks and Dependencies

Las versiones no aparecen en el `pom.xml`: las gestiona el BOM del padre Spring Boot 3.4.3. Las versiones resueltas son [TODO] porque Maven no se ejecutó.

| Dependency | Version | Role in system | Evidence |
|------------|---------|----------------|----------|
| `spring-boot-starter-web` | Gestionada por el padre (3.4.3) | API REST (`@RestController`) | `pom.xml:7`, `NotificationController.java:20` |
| `spring-boot-starter-data-jpa` | Gestionada por el padre | Persistencia JPA/Hibernate y repositorio Spring Data | `pom.xml:8`, `NotificationRepository.java:7` |
| `spring-boot-starter-validation` | Gestionada por el padre | Bean Validation en el cuerpo de la petición | `pom.xml:9`, `NotificationController.java:23-26,30` |
| `com.h2database:h2` (scope `runtime`) | Gestionada por el padre [TODO versión resuelta] | Base de datos embebida en fichero | `pom.xml:10`, `application.properties:3` |

Todas las dependencias declaradas en `<dependencies>` son de producción salvo `spring-boot-starter-test` (scope `test`, `pom.xml:11`).

### 3) Development Toolchain

| Tool | Purpose | Evidence |
|------|---------|----------|
| `spring-boot-starter-test` | Tests: JUnit 5, AssertJ, contexto Spring (`@SpringBootTest`) | `pom.xml:11`, `NotificationServiceTest.java:3-4,9,12` |
| `spring-boot-maven-plugin` | Empaquetado y ejecución (`spring-boot:run`) | `pom.xml:13` |
| Linter / formatter | No configurados en el repositorio | Scan: "LINTING AND FORMATTING CONFIG"; `git ls-files` |

### 4) Key Commands

Comandos estándar de Maven según el `pom.xml`. **No ejecutados** en esta ejecución:

```bash
mvn -B package -DskipTests   # [TODO] no verificado
mvn test                     # [TODO] no verificado
mvn spring-boot:run          # [TODO] no verificado
```

Instalación de dependencias: [TODO]; no hay script ni documentación en el repositorio que la describa.
Lint: ninguno configurado.

### 5) Environment and Config

- Config sources: `src/main/resources/application.properties` (único fichero de configuración; no hay perfiles `application-*.properties`).
- Required env vars: ninguna. No se encontraron lecturas de variables de entorno en `src/` (búsqueda de `System.getenv` y `@Value` sin coincidencias). [TODO] confirmar requisitos de despliegue.
- Valores fijos relevantes: puerto `8104` (`application.properties:2`); base de datos en `./data/notification-service` relativa al directorio de trabajo (`application.properties:3`).
- Deployment/runtime constraints: [TODO] no hay `Dockerfile`, manifiestos de despliegue ni documentación de runtime en el repositorio.

### 6) Evidence

- `pom.xml`
- `src/main/resources/application.properties`
- `src/main/java/com/example/bank/notification/NotificationApplication.java`
- `.github/workflows/generate-codebase-knowledge.md:12` (skill pinned; workflow de generación, no forma parte del servicio)
- Scan: secciones "STACK DETECTION" y "CI/CD PIPELINES"

## Extended Sections (Optional)

No se añaden secciones opcionales: el repositorio es pequeño y las secciones obligatorias cubren su complejidad.
