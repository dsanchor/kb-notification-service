# Relaciones técnicas del repositorio

## 1. Identidad y procedencia

| Campo | Valor |
|---|---|
| Versión del contrato | `3.0` |
| ID de documento | `doc:github:dsanchor/kb-notification-service:docs/graph/RELATIONSHIPS.md` |
| Tipo de fuente | `github` |
| Propietario / repositorio | `dsanchor` / `kb-notification-service` |
| URL | https://github.com/dsanchor/kb-notification-service |
| Ruta del documento fuente | `docs/graph/RELATIONSHIPS.md` |
| Commit analizado (código) | `0e562f90eea377ca0c09e0ba40e2a824b6ec0484` |
| Fecha de extracción | 2026-12-24 |

## Componente

El componente `github:dsanchor/kb-notification-service:Componente:notification-service` (`Componente`, nombre `notification-service`) es una aplicación Spring Boot ejecutable. Su identificador se deriva del artefacto declarado en `pom.xml:4`. La clase de arranque, anotada con `@SpringBootApplication` y con un método `main`, está en `src/main/java/com/example/bank/notification/NotificationApplication.java:6-8`, y el empaquetado ejecutable se declara con `spring-boot-maven-plugin` en `pom.xml:13`. El nombre de la aplicación y el puerto HTTP se fijan en `src/main/resources/application.properties:1-2`.

## Interfaz REST de notificaciones

El componente `github:dsanchor/kb-notification-service:Componente:notification-service` expone la interfaz REST `github:dsanchor/kb-notification-service:Interfaz:api-v1-notifications` (`Interfaz`), cuya raíz es `/api/v1/notifications`.

Evidencia: `src/main/java/com/example/bank/notification/api/NotificationController.java:20-21` (`@RestController` y `@RequestMapping`).

Operaciones HTTP observadas en ese controlador:

- `POST /api/v1/notifications` recibe el cuerpo `NotificationRequest`, con los campos `eventId`, `customerId`, `transferId` y `type` validados en `NotificationController.java:23-26`, y responde con código 202 (`NotificationController.java:29-31`).
- `GET /api/v1/notifications/{eventId}` devuelve una notificación por su identificador (`NotificationController.java:33-34`).
- `GET /api/v1/notifications?customerId=` devuelve las notificaciones de un cliente (`NotificationController.java:35-36`).

## Almacén de datos de notificaciones

El componente `github:dsanchor/kb-notification-service:Componente:notification-service` usa el almacén `github:dsanchor/kb-notification-service:AlmacenDatos:h2-file-notification-service` (`AlmacenDatos`), una base de datos H2 en fichero `./data/notification-service` configurada en `src/main/resources/application.properties:3`. El driver H2 se declara con alcance de ejecución en `pom.xml:10`, y el esquema se gestiona con `spring.jpa.hibernate.ddl-auto=update` (`application.properties:4`).

Dirección y operaciones observadas:

- Escritura: el alta guarda una nueva notificación con `save` (`src/main/java/com/example/bank/notification/service/NotificationService.java:27`).
- Lectura: el alta comprueba si el `eventId` ya existe con `findById` (`NotificationService.java:18`); la consulta por identificador usa `findById` (`NotificationService.java:32`); y la consulta por cliente usa `findByCustomerIdOrderByReceivedAtDesc` (`NotificationService.java:38`), método declarado en `src/main/java/com/example/bank/notification/repository/NotificationRepository.java:8`.

La entidad `Notification` se corresponde con la tabla `notification_requests` dentro de ese almacén (`src/main/java/com/example/bank/notification/domain/Notification.java:12`), y el repositorio Spring Data que la gestiona es `NotificationRepository` (`src/main/java/com/example/bank/notification/repository/NotificationRepository.java:7`).

## Conteo

Relationship count: 2
