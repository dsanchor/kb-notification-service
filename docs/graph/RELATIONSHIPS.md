# Relaciones técnicas del repositorio

## 1. Identidad y procedencia

| Campo | Valor |
|---|---|
| Versión del contrato | `2.0` |
| ID de documento | `doc:github:dsanchor/kb-notification-service:docs/graph/RELATIONSHIPS.md` |
| Tipo de fuente | `github` |
| Propietario / repositorio | `dsanchor` / `kb-notification-service` |
| URL | https://github.com/dsanchor/kb-notification-service |
| Ruta del documento fuente | `docs/graph/RELATIONSHIPS.md` |
| Commit analizado (código) | `ea0d3d8a927b4b610218fdb3d677e96592968279` |
| Fecha de extracción | 2026-12-24 |

## 2. Relaciones soportadas

Cada bloque es una relación directa con evidencia en el commit analizado y repite su procedencia.

### R1: expone

| Campo | Valor |
|---|---|
| Origen | `maven:com.example.bank:notification-service` (`Componente`; servicio de notificaciones) |
| Predicado | `expone` |
| Destino | `github:dsanchor/kb-notification-service:Interfaz:api-v1-notifications` (`Interfaz`; API REST de notificaciones) |
| Protocolo y rutas observadas | HTTP: `POST /api/v1/notifications`, `GET /api/v1/notifications/{eventId}`, `GET /api/v1/notifications?customerId=` |
| Evidencia | `src/main/java/com/example/bank/notification/api/NotificationController.java:20-21` (`@RestController`, `@RequestMapping`), `:29-30` (POST), `:33-34` (GET por id), `:35-36` (GET por `customerId`) |
| Repositorio | `dsanchor/kb-notification-service` (https://github.com/dsanchor/kb-notification-service) |
| Commit analizado | `ea0d3d8a927b4b610218fdb3d677e96592968279` |

### R2: usaAlmacen

| Campo | Valor |
|---|---|
| Origen | `maven:com.example.bank:notification-service` (`Componente`; servicio de notificaciones) |
| Predicado | `usaAlmacen` |
| Destino | `github:dsanchor/kb-notification-service:AlmacenDatos:h2-file-notification-service` (`AlmacenDatos`; base de datos H2 en fichero `./data/notification-service`, tabla `notification_requests`) |
| Dirección | Lectura y escritura |
| Evidencia | `src/main/resources/application.properties:3-4` (URL del datasource); `pom.xml:10` (driver H2, scope `runtime`); `src/main/java/com/example/bank/notification/repository/NotificationRepository.java:7`; `src/main/java/com/example/bank/notification/domain/Notification.java:12` (tabla); `src/main/java/com/example/bank/notification/service/NotificationService.java:18,32,38` (lectura: `findById`, `findByCustomerIdOrderByReceivedAtDesc`), `:27` (escritura: `save`) |
| Repositorio | `dsanchor/kb-notification-service` (https://github.com/dsanchor/kb-notification-service) |
| Commit analizado | `ea0d3d8a927b4b610218fdb3d677e96592968279` |

## 3. Conteo

Relationship count: 2
