# Relaciones técnicas del repositorio

> Estado: **pendiente de revisión humana**. Documento propuesto por el workflow; no está aprobado.
> Uso: entrada para un pipeline de extracción de grafo. No es un grafo importado ni prueba que la extracción o la resolución de entidades hayan tenido éxito.

## 1. Identidad y procedencia

| Campo | Valor |
|---|---|
| Versión del contrato | `1.0` |
| ID de documento | `doc:github:dsanchor/kb-notification-service:docs/graph/RELATIONSHIPS.md` (provisional; el repositorio no define un identificador canónico) |
| Tipo de fuente | `github` |
| Propietario / repositorio | `dsanchor` / `kb-notification-service` |
| URL | https://github.com/dsanchor/kb-notification-service |
| Ruta del documento fuente | `docs/graph/RELATIONSHIPS.md` |
| Commit analizado (código) | `cba355330d38d7e8a7ff56c33dbf1a275983908c` (`git rev-parse HEAD`) |
| Fecha de extracción | 2026-12-24 |
| Rama de publicación | [TODO] no publicado todavía; la PR es borrador |
| Commit de documentación | [TODO] se conocerá tras el commit de la PR |
| Revisión | Pendiente. No hay aprobación humana. |
| Skills configurados | `acquire-codebase-knowledge@0205208ddd355a41ddf4936838748f74047f08fa`; `map-repository-relationships@006318fa22ded6e9c3336798c18ad1399cc4c3f7` (`.github/workflows/generate-codebase-knowledge.md:12,14`) |

El análisis se basa solo en ficheros rastreados por Git en el commit indicado. El directorio `.github/skills/` no está rastreado y no se usa como evidencia de relaciones del servicio.

## 2. Entidades

| Identificador | Tipo | Nombre | Estabilidad del identificador | Alias / tipo técnico | Evidencia |
|---|---|---|---|---|---|
| `maven:com.example.bank:notification-service` | `Componente` | Servicio de notificaciones | Canónico (coordenadas Maven) | Aplicación Spring Boot empaquetable y ejecutable | `pom.xml:3-5,13`; `src/main/java/com/example/bank/notification/NotificationApplication.java:6-8` |
| `prov:sistema:notification-service` | `Sistema` | notification-service | Provisional | Nombre de aplicación Spring | `pom.xml:4`; `src/main/resources/application.properties:1` |
| `prov:interfaz:notification-service:api-v1-notifications` | `Interfaz` | API REST de notificaciones | Provisional (no hay contrato OpenAPI en el repositorio) | `POST /api/v1/notifications`, `GET /api/v1/notifications/{eventId}`, `GET /api/v1/notifications?customerId=` | `src/main/java/com/example/bank/notification/api/NotificationController.java:20-21,29-36` |
| `prov:almacen:h2-file:notification-service` | `AlmacenDatos` | Base de datos H2 en fichero | Provisional | `jdbc:h2:file:./data/notification-service`; tabla `notification_requests` | `src/main/resources/application.properties:3-4`; `pom.xml:10`; `src/main/java/com/example/bank/notification/domain/Notification.java:12` |
| `prov:componente:github-actions:publish-codebase-docs` | `Componente` | Job de publicación de documentación (CI) | Provisional | Workflow de GitHub Actions; no forma parte del servicio | `.github/workflows/publish-codebase-docs.yml:1,3-10,21-24` |
| `prov:almacen:azure-blob:github-knowledge` | `AlmacenDatos` | Contenedor Azure Blob `github-knowledge` | Provisional; cuenta de almacenamiento no resuelta | La cuenta procede de la variable `BRAIN_STORAGE_ACCOUNT_NAME`, cuyo valor no está en el repositorio | `.github/workflows/publish-codebase-docs.yml:32,52,58` |
| `prov:almacen:azure-blob:graph-knowledge` | `AlmacenDatos` | Contenedor Azure Blob `graph-knowledge` | Provisional; cuenta de almacenamiento no resuelta | La cuenta procede de `BRAIN_GRAPH_STORAGE_ACCOUNT_NAME`, cuyo valor no está en el repositorio | `.github/workflows/publish-codebase-docs.yml:113,121` |

Elementos que **no** se modelan como entidades, por falta de evidencia o por no ser unidades desplegables del servicio:

- Clases internas `NotificationService`, `NotificationRepository` y `Notification`: no son componentes desplegables por separado.
- Cliente o productor que llama a la API: no es identificable en el repositorio (ver sección 4).
- Eventos (`Evento`): no hay mensajería en `src/`. `eventId` y `Notification.Type` (`Notification.java:14`) son campos de datos, no canales de evento.
- Base H2 en memoria `notifications-test` (`src/test/java/com/example/bank/notification/NotificationServiceTest.java:12`): solo la usa el test.
- Generación de documentación (`.github/workflows/generate-codebase-knowledge.md`) y skills configurados: herramientas de análisis, no componentes del servicio.

## 3. Relaciones

Todas las relaciones siguientes están pendientes de revisión humana del documento. El commit analizado de cada una es `cba355330d38d7e8a7ff56c33dbf1a275983908c`.

### 3.1 Relaciones respaldadas por evidencia directa

| ID | Origen (tipo) | Predicado | Destino (tipo) | Evidencia (ruta:líneas) | Notas de dirección |
|---|---|---|---|---|---|
| R1 | `maven:com.example.bank:notification-service` (`Componente`) | `expone` | `prov:interfaz:notification-service:api-v1-notifications` (`Interfaz`) | `src/main/java/com/example/bank/notification/api/NotificationController.java:20-21` (`@RestController`, `@RequestMapping`), `:29-30` (POST), `:33-34` (GET por id), `:35-36` (GET por `customerId`) | No aplica |
| R2 | `maven:com.example.bank:notification-service` (`Componente`) | `usaAlmacen` | `prov:almacen:h2-file:notification-service` (`AlmacenDatos`) | `src/main/resources/application.properties:3-4` (URL y `ddl-auto=update`); `pom.xml:10` (driver H2 en runtime); `src/main/java/com/example/bank/notification/repository/NotificationRepository.java:7`; `src/main/java/com/example/bank/notification/service/NotificationService.java:18,27,32,38`; `src/main/java/com/example/bank/notification/domain/Notification.java:12` | Lectura: `findById` (`NotificationService.java:18,32`) y `findByCustomerIdOrderByReceivedAtDesc` (`:38`). Escritura: `save` (`:27`). Gestión de esquema: `ddl-auto=update` |

### 3.2 Relaciones pendientes de revisión

Hay evidencia de acceso o de pertenencia, pero no basta para afirmar la relación sin confirmación humana.

| ID | Origen (tipo) | Predicado propuesto | Destino (tipo) | Evidencia (ruta:líneas) | Motivo de la pendencia |
|---|---|---|---|---|---|
| P1 | `maven:com.example.bank:notification-service` (`Componente`) | `perteneceA` | `prov:sistema:notification-service` (`Sistema`) | `pom.xml:4`; `src/main/resources/application.properties:1` | El único indicio es que el artefacto y la aplicación tienen el mismo nombre. No hay agrupación explícita de componentes en el repositorio. |
| P2 | `prov:componente:github-actions:publish-codebase-docs` (`Componente`) | `usaAlmacen` (escritura y borrado) | `prov:almacen:azure-blob:github-knowledge` (`AlmacenDatos`) | `.github/workflows/publish-codebase-docs.yml:58,81-89` (subida), `:91-107` (comprobación y borrado) | El acceso es directo, pero la cuenta de almacenamiento no se puede identificar desde el repositorio. El componente es CI y no forma parte del servicio. |
| P3 | `prov:componente:github-actions:publish-codebase-docs` (`Componente`) | `usaAlmacen` (escritura y borrado) | `prov:almacen:azure-blob:graph-knowledge` (`AlmacenDatos`) | `.github/workflows/publish-codebase-docs.yml:121,132-134` (subida), `:136-142` (comprobación y borrado) | Igual que P2: la cuenta de almacenamiento no se puede identificar desde el repositorio. |

### 3.3 Predicados no asertados

- `llamaA`, `invoca`: no hay ninguna llamada saliente ni cliente HTTP en `src/` (búsqueda sin coincidencias de `RestTemplate`, `WebClient`, `HttpClient`, `FeignClient`).
- `publica`, `consume`: no hay mensajería ni listeners en `src/` (búsqueda sin coincidencias de Kafka, RabbitMQ, JMS, `@EventListener`, `@Scheduled`).

## 4. Preguntas abiertas y limitaciones

1. [ASK USER] ¿Qué cliente o componente externo invoca `POST /api/v1/notifications` y las consultas `GET`? El repositorio no contiene ningún productor ni consumidor (`NotificationController.java:29-36`), así que no hay relaciones entrantes asertadas.
2. [ASK USER] ¿Los eventos de transferencia llegan solo por HTTP? No hay mensajería en el código. Confirmar si existe otro canal que deba modelarse como `Evento`.
3. [ASK USER] ¿Qué almacén usa producción? `src/main/resources/application.properties:3` define solo H2 en fichero, sin perfiles ni otro datasource.
4. [ASK USER] ¿Qué cuentas de Azure Storage corresponden a las variables `BRAIN_STORAGE_ACCOUNT_NAME` y `BRAIN_GRAPH_STORAGE_ACCOUNT_NAME`? Sin esa identidad, P2 y P3 no se pueden resolver.
5. [ASK USER] ¿Corresponde `perteneceA` (P1)? Hay un solo artefacto y no hay agrupación explícita.
6. Limitación: no se ejecutó Maven ni la aplicación en esta ejecución. La resolución de la ruta relativa `./data/notification-service` y la creación de la tabla no están verificadas en tiempo de ejecución. [TODO]
7. Limitación: el test sustituye la URL de datos por una base H2 en memoria (`NotificationServiceTest.java:12`). No se modela como almacén del componente de producción.
8. Limitación: `.github/workflows/generate-codebase-knowledge.md:12,14` configura skills cuyo origen es otro repositorio. No se leyó ni se usó como evidencia de este servicio.
9. Conflictos de evidencia: no se han identificado conflictos entre los ficheros analizados.

## 5. Actualización y retirada

- Documento a reemplazar: ninguno. El directorio `docs/graph/` estaba vacío en el commit analizado; este es el primer documento de relaciones del repositorio.
- Si se elimina o cambia una fuente, la retirada de nodos o aristas del grafo requiere un proceso de reconciliación externo. Este documento no borra nada automáticamente.
- Al cambiar el commit analizado hay que repetir el análisis. La fecha de extracción solo se conserva si el commit y las evidencias no cambian.
