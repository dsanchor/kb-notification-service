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
| Commit analizado (código) | `efdebfb149ae4096b7b5c99b1744cd4d78d69ce3` |
| Fecha de extracción | 2026-12-24 |

## Componente

El servicio de notificaciones es una aplicación Spring Boot ejecutable, identificada como `maven:com.example.bank:notification-service` (`Componente`). Sus coordenadas Maven se declaran en `pom.xml:4`, y su clase de arranque, anotada con `@SpringBootApplication` y con un método `main`, está en `src/main/java/com/example/bank/notification/NotificationApplication.java:6-8`.

## Interfaz REST de notificaciones

El componente `maven:com.example.bank:notification-service` expone la API REST `github:dsanchor/kb-notification-service:Interfaz:api-v1-notifications` (`Interfaz`), con raíz `/api/v1/notifications`.

Evidencia: `src/main/java/com/example/bank/notification/api/NotificationController.java:20-21` (`@RestController` y `@RequestMapping`).

Operaciones HTTP observadas en ese controlador:

- `POST /api/v1/notifications` recibe el cuerpo `NotificationRequest`, con los campos `eventId`, `customerId`, `transferId` y `type` validados en `NotificationController.java:23-26`, y responde con código 202 (`NotificationController.java:29-31`).
- `GET /api/v1/notifications/{eventId}` devuelve una notificación por su identificador (`NotificationController.java:33-34`).
- `GET /api/v1/notifications?customerId=` devuelve la lista de notificaciones de un cliente (`NotificationController.java:35-36`).

## Almacén de datos de notificaciones

El componente `maven:com.example.bank:notification-service` lee y escribe el almacén `github:dsanchor/kb-notification-service:AlmacenDatos:h2-file-notification-service` (`AlmacenDatos`), una base de datos H2 en fichero `./data/notification-service` configurada en `src/main/resources/application.properties:3`. El driver H2 se declara con alcance de ejecución en `pom.xml:10`.

Dirección y operaciones observadas:

- Escritura: el alta guarda una nueva notificación con `save` (`src/main/java/com/example/bank/notification/service/NotificationService.java:27`).
- Lectura: el alta comprueba si el `eventId` ya existe con `findById` (`NotificationService.java:18`); la consulta por identificador usa `findById` (`NotificationService.java:32`); y la consulta por cliente usa `findByCustomerIdOrderByReceivedAtDesc` (`NotificationService.java:38`), método declarado en `src/main/java/com/example/bank/notification/repository/NotificationRepository.java:8`.

La entidad `Notification` se corresponde con la tabla `notification_requests` (`src/main/java/com/example/bank/notification/domain/Notification.java:12`), y el repositorio Spring Data que la gestiona es `NotificationRepository` (`src/main/java/com/example/bank/notification/repository/NotificationRepository.java:7`).

## Conteo

Relationship count: 2
