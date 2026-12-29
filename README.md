# Control Device API

API REST en Spring Boot para la gestión de usuarios y dispositivos de control, con autenticación mediante JWT, publicación de mensajes MQTT, migraciones de base de datos con Liquibase y una pila de operaciones y observabilidad basada en Docker Compose.

## Tecnologías

- **Java 21** y **Spring Boot 3.5.16** con Gradle.
- **Spring Web**, **Spring Security** y **JJWT** para autenticación con tokens Bearer.
- **Spring Data JPA** con base de datos **H2 en memoria** y **Liquibase** para el esquema.
- **Eclipse Paho** para integración con un broker **MQTT**.
- **Springdoc OpenAPI** para documentación interactiva con Swagger UI.
- **Spring Boot Actuator** y **Micrometer Prometheus** para métricas.
- **JUnit 5**, **Cucumber** y **Mockito** para pruebas unitarias y de integración.
- **Docker**, **Nginx**, **Prometheus**, **Blackbox Exporter** y **Grafana** para el despliegue y la observabilidad.

## Requisitos

- JDK 21.
- Un broker MQTT accesible para publicar y recibir mensajes (por defecto `tcp://localhost:1883`). La aplicación arranca aunque el broker no esté disponible: reintenta la conexión en segundo plano y devuelve `503` al publicar mientras está desconectada.
- Docker o Podman con Compose para levantar la pila de operaciones.

## Estructura del proyecto

```text
.
├── .github/workflows/ci.yml     CI: tests y publicación de la imagen en Quay
├── .opencode/                   Configuración de OpenCode: skills, comandos y agentes
├── docs/                        Specs SDD y guías del flujo de desarrollo
│   ├── sdd/                     Plantilla y workflow Spec-Driven Development
│   └── specs/                   Especificaciones versionadas por funcionalidad
├── AGENTS.md                    Guía del proyecto para agentes de IA (arquitectura, comandos, reglas)
├── Dockerfile                   Imagen JRE de la aplicación
├── build.gradle                 Dependencias y tareas (test, integrationTest, bootJar)
├── ops/                         Stack de Docker Compose y configuración de operaciones
├── src/main/                    Código de la aplicación Spring Boot
├── src/test/                    Pruebas unitarias
├── src/integration-test/        Pruebas de integración con Cucumber
├── TESTING.md                   Detalle de la estrategia de pruebas y CI
└── README.md
```

La aplicación se organiza en los paquetes `config`, `controller`, `dto`, `entity`, `exception`, `mapper`, `repository`, `security` y `service` bajo `src/main/java/com/control`.

## Puesta en marcha

### Ejecución local

```powershell
.\gradlew.bat bootRun
```

La aplicación escucha en `http://localhost:8080`. Las variables principales son:

| Variable | Valor por defecto | Descripción |
| --- | --- | --- |
| `MQTT_BROKERURL` | `tcp://localhost:1883` | URL del broker MQTT |
| `MQTT_TOPIC` | `java/prueba/mqtt` | Topic por defecto para publicar |
| `MQTT_USERNAME` | vacío | Usuario opcional para autenticación en el broker MQTT |
| `MQTT_PASSWORD` | vacío | Contraseña opcional para autenticación en el broker MQTT |

> La base H2 es en memoria y se inicializa en cada arranque mediante Liquibase. La consola H2 está disponible en `http://localhost:8080/h2-console`; su acceso remoto solo se habilita explícitamente en el entorno de Compose.

#### Resiliencia MQTT

- `MqttConfig` crea el cliente Paho sin conectar y un `TaskScheduler` dedicado; la conexión se inicia de forma asíncrona al arrancar la aplicación.
- Si el broker no está disponible, `MqttService` reintenta con backoff exponencial de `1s` a `30s` sin bloquear el arranque ni el login JWT.
- Al reconectar, vuelve a suscribirse al topic configurado y reintenta suscripciones fallidas.
- `POST /api/mqtt/publish` devuelve `503 Service Unavailable` con el cuerpo `MQTT broker unavailable, retry later` mientras el cliente no esté conectado.

### Endpoints principales

| Método | Ruta | Autenticación | Descripción |
| --- | --- | --- | --- |
| `POST` | `/api/auth/register` | Pública | Registra un usuario y devuelve un token JWT |
| `POST` | `/api/auth/login` | Pública | Inicia sesión y devuelve un token JWT |
| `GET` | `/user` | Bearer JWT | Lista los usuarios registrados |
| `POST` | `/api/mqtt/publish?topic=...&message=...` | Bearer JWT | Publica un mensaje MQTT |

Otros recursos útiles:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Actuator: `/actuator/health`, `/actuator/info`, `/actuator/prometheus`

Los errores de autenticación devuelven `401`, los errores de validación devuelven `400`, el broker MQTT no disponible devuelve `503` y los errores internos devuelven `500`.

### Base de datos y migraciones

Los cambios de esquema se encuentran en `src/main/resources/db/changelog/`:

- `db.changelog-master.yaml` incluye los changelogs.
- `changes/create-schema-cd.yaml` crea el esquema `CD`.
- `changes/db.changelog-TCD01_USR.yaml` crea la tabla `TCD01_USR` de usuarios.
- `changes/db.changelog-initialize.yaml` contiene la inicialización.

Las entidades extienden `BaseEntity`, que rellena automáticamente los campos de auditoría (creación, actualización y usuario).

### Pruebas

```powershell
# Pruebas unitarias
.\gradlew.bat test

# Pruebas de integración con Cucumber
.\gradlew.bat integrationTest

# Unitarias + integración
.\gradlew.bat check
```

Se pueden filtrar escenarios de Cucumber con `-PcucumberTags="@auth"`, `@user` o `@mqtt`. Más detalles en [TESTING.md](TESTING.md).

### Imagen Docker

El `Dockerfile` parte de `eclipse-temurin:21-jre-alpine`, copia el jar ya construido y ejecuta la aplicación con el usuario no root `appuser` (UID 10001).

```powershell
.\gradlew.bat bootJar
docker build --build-arg APP_VERSION=0.0.1-SNAPSHOT -t control-device-app:latest .
docker run --rm -p 8080:8080 -e MQTT_BROKERURL=tcp://host.docker.internal:1883 control-device-app:latest
```

## Operaciones (`ops/`)

La carpeta `ops/` concentra el stack local y la configuración de monitorización e ingress.

| Archivo | Propósito |
| --- | --- |
| `ops/compose.yml` | Define los servicios de la pila local |
| `ops/mosquitto.conf` | Configuración del broker Eclipse Mosquitto |
| `ops/ingress-nginx.conf` | Reverse proxy Nginx hacia frontend y backend |
| `ops/prometheus.yml` | Scraping de métricas y sondas de Blackbox Exporter |
| `ops/blackbox.yml` | Módulo HTTP 2xx para sondas externas |
| `ops/control-device-app-alerts.yml` | Reglas de alertas de Prometheus |
| `ops/.env` | Variable `GRAFANA_ADMIN_PASSWORD` (ignorado por Git) |

### Servicios de Compose

| Servicio | Imagen | Puerto host | Función |
| --- | --- | --- | --- |
| `ingress` | `nginx:alpine` | `80` | Punto de entrada HTTP: `/` al frontend, `/api/` y `/user` al backend |
| `control-device-app` | Construida desde el `Dockerfile` | `8080` | API Spring Boot |
| `status-viewer-app` | `quay.io/jorvacode/status-viewer-app:latest` | `3000` | Frontend visual de estado |
| `mqtt` | `eclipse-mosquitto:2` | `1883` | Broker MQTT con healthcheck |
| `prometheus` | `prom/prometheus:latest` | `9090` | Recolector de métricas y alertas |
| `blackbox-exporter` | `prometheus/blackbox-exporter:latest` | `9115` | Sondas HTTP de liveness, readiness y health |
| `grafana` | `grafana/grafana:latest` | `3001` | Visualización de métricas |

El compose construye la aplicación con contexto en la raíz del repositorio, por lo que el jar debe existir antes de levantarlo. Define primero la contraseña de Grafana en `ops/.env`:

```dotenv
GRAFANA_ADMIN_PASSWORD=elige-una-contraseña-segura
```

Después:

```powershell
.\gradlew.bat bootJar

# Desde la raíz del repositorio
podman compose -f ops/compose.yml up --build -d

# Alternativa con Docker
docker compose -f ops/compose.yml up --build -d

# Detener la pila
podman compose -f ops/compose.yml down
```

Grafana queda disponible en `http://localhost:3001` con usuario `admin` y la contraseña indicada en `ops/.env`. El acceso a la consola H2 remota se activa solo dentro del contenedor mediante `SPRING_H2_CONSOLE_SETTINGS_WEBALLOWOTHERS`; no se habilita de forma global en `application.properties`.

### Ingress con Nginx

`ops/ingress-nginx.conf` escucha en el puerto `80`:

- `/` se envía a `status-viewer-app:80`.
- `/api/` se envía a `control-device-app:8080` conservando el prefijo `/api/`.
- `/user` se envía a `control-device-app:8080`.

### Observabilidad

- **Prometheus** hace scraping de `control-device-app:8080/actuator/prometheus` cada 15 segundos.
- **Blackbox Exporter** comprueba externamente:
  - `http://control-device-app:8080/actuator/health/liveness`
  - `http://control-device-app:8080/actuator/health/readiness`
  - `http://control-device-app:8080/actuator/health`
- **Alertas** (`ops/control-device-app-alerts.yml`):
  - Críticas: aplicación caída, tasa de respuestas 5xx superior al 5 %, fallo de liveness, fallo de readiness y fallo de la sonda de contrato.
  - Advertencias: latencia p95 superior a 500 ms y reinicio reciente del proceso.
- **Grafana** consume Prometheus como fuente de datos y permite crear paneles sobre las métricas expuestas por Actuator.

Los endpoints `/actuator/health/**`, `/actuator/info` y `/actuator/prometheus` están permitidos sin JWT para que Prometheus y Blackbox puedan consultarlos. En un despliegue expuesto a Internet conviene protegerlos mediante red privada, autenticación o un ingress adicional.

## Integración continua y publicación

El workflow `.github/workflows/ci.yml` se ejecuta en cada `push`, `pull_request` y ejecución manual:

1. **Job `test`**: instala JDK 21, ejecuta `./gradlew test` y `./gradlew integrationTest`, y publica los informes de pruebas como artefacto.
2. **Job `publish-image`**: solo se ejecuta en `main`. Construye el jar, inicia sesión en Quay.io y publica:
   - `quay.io/jorvacode/control-device-app:latest`
   - `quay.io/jorvacode/control-device-app:<sha-del-commit>`

Requiere los secretos de repositorio `QUAY_USERNAME` y `QUAY_PASSWORD`. El repositorio de Quay debe existir previamente y las credenciales deben tener permisos de escritura.

## OpenCode y skills

El repositorio incluye configuración para [OpenCode](https://opencode.ai) en el directorio `.opencode/`, además de `AGENTS.md` y `docs/sdd/` para el flujo de trabajo **Spec-Driven Development (SDD)**.

### Configuración de OpenCode

- `.opencode/opencode.jsonc` define el modelo por defecto, el agente por defecto (`build`), la configuración de agentes y servidores MCP.
- El servidor MCP `filesystem` apunta a una ruta local de la máquina del desarrollador (`C:/Users/Jorva/MCP`); ajústala a tu entorno si usas esa integración.
- `.opencode/agents/` contiene agentes propios: `revisor.md` (revisión de código en modo subagente sin permisos de edición) y `depurador.md` (depuración guiada de errores).
- `.opencode/commands/` contiene los comandos SDD `/spec-feature`, `/implement-spec` y `/verify-spec`.
- `.opencode/.gitignore` excluye `node_modules`, `package.json`, `package-lock.json` y `bun.lock`, por lo que las dependencias locales de OpenCode no se versionan.

### Skills

Una skill de OpenCode es una instrucción especializada que se guarda en:

```text
.opencode/skills/<nombre-de-la-skill>/SKILL.md
```

El archivo comienza con un frontmatter YAML con `name` y `description`. OpenCode detecta la skill por su descripción y carga sus instrucciones cuando la tarea coincide con ella. Un ejemplo de estructura:

```markdown
---
name: nombre-de-la-skill
description: Cuándo debe utilizarse esta skill.
---

# Objetivo

Instrucciones detalladas para la tarea.
```

Skills incluidas actualmente:

| Skill | Propósito |
| --- | --- |
| `sdd-workflow` | Metodología SDD: redactar, aprobar, implementar y verificar specs en `docs/specs/` |
| `java-architecture` | Clean Code, SOLID, patrones de diseño, capas e inyección de dependencias |
| `java-api-security` | Endpoints REST, DTOs, validación, códigos HTTP, OpenAPI y JWT |
| `java-persistence` | Entidades JPA, repositorios Spring Data, transacciones y Liquibase |
| `java-messaging` | MQTT/Paho, reconexión, backoff, callbacks y resiliencia |
| `java-testing` | Tests unitarios JUnit 5 + Mockito e integración Cucumber/Spring Boot |
| `git-conventional-commit` | Mensajes de commit siguiendo **Conventional Commits** |

La skill `git-conventional-commit` indica:

- Tipos permitidos: `feat`, `fix`, `docs`, `style`, `refactor`, `test`, `chore`, `perf`, `build`, `ci`.
- Formato: `tipo(scope): descripción`.
- Descripción en presente, sin punto final, sin mayúscula inicial y con un máximo de 72 caracteres.
- Si falta información para clasificar el cambio, pregunta antes de generar el commit.

Para añadir una nueva skill, crea su carpeta dentro de `.opencode/skills/`, añade `SKILL.md` con el frontmatter correspondiente y describe claramente cuándo debe activarse.

### Flujo SDD con OpenCode

El flujo recomendado para nuevas funcionalidades está documentado en [docs/sdd/WORKFLOW.md](docs/sdd/WORKFLOW.md):

```text
Idea -> /spec-feature -> revisar y aprobar spec (Approved) -> /implement-spec -> /verify-spec -> commit
```

| Comando | Resultado |
| --- | --- |
| `/spec-feature <requisito>` | Crea `docs/specs/<feature>.md` (estado `Draft`) siguiendo `docs/sdd/SPEC_TEMPLATE.md`, preguntando antes si falta contexto |
| `/implement-spec docs/specs/<feature>.md` | Implementa una spec `Approved`/`In Progress` aplicando las skills Java y añadiendo tests |
| `/verify-spec docs/specs/<feature>.md` | Verifica cada `AC-*` contra los tests, ejecuta `test -> integrationTest -> check -> bootJar` y marca la spec como `Implemented` si todo pasa |

Las especificaciones se versionan en `docs/specs/`. La guía del proyecto para agentes (`AGENTS.md`) resume arquitectura, comandos, reglas de estilo y convenciones de pruebas.

## Documentación relacionada

- [AGENTS.md](AGENTS.md): guía del proyecto para agentes de IA (arquitectura, comandos, estilo y reglas).
- [docs/sdd/WORKFLOW.md](docs/sdd/WORKFLOW.md): flujo Spec-Driven Development y uso de skills/comandos.
- [docs/sdd/SPEC_TEMPLATE.md](docs/sdd/SPEC_TEMPLATE.md): plantilla de especificaciones.
- [TESTING.md](TESTING.md): estructura de las pruebas de integración, comandos y publicación de la imagen.
- [HELP.md](HELP.md): referencias oficiales de Spring Boot y enlaces útiles del proyecto.
