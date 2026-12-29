# AGENTS.md

## Project

Java 21 + Spring Boot 3.5 API with Gradle. Single Spring Boot application under
`src/main/java/com/control`. It manages users and devices with JWT authentication,
JPA/H2 persistence, Liquibase migrations, MQTT integration through Eclipse Paho,
OpenAPI documentation and Actuator/Prometheus observability.

## Commands

```powershell
.\gradlew.bat test              # unit tests (JUnit 5 + Mockito)
.\gradlew.bat integrationTest   # Cucumber integration tests
.\gradlew.bat check             # unit + integration tests
.\gradlew.bat bootJar           # build executable Spring Boot jar
.\gradlew.bat bootRun           # run the application locally
```

On Linux/macOS/Git Bash use `./gradlew` instead of `.\gradlew.bat`.

## Verification order

```text
test -> integrationTest -> check -> bootJar
```

CI runs `./gradlew test` and `./gradlew integrationTest`. There is currently no
Checkstyle, Spotless or JaCoCo plugin configured.

## Architecture

Packages under `src/main/java/com/control/`:

- `config/`: Spring configuration (`SecurityConfig`, `MqttConfig`,
  `PasswordEncoderConfig`, `OpenApiConfig`).
- `controller/`: thin REST controllers (`AuthController`, `UserController`,
  `MqttTestController`). Delegate business logic to services.
- `dto/`: request/response contracts. Do not expose JPA entities directly.
- `entity/`: JPA entities extending `BaseEntity` for audit fields.
- `exception/`: centralized error handling (`GlobalExceptionHandler`,
  `ErrorResponse`).
- `mapper/`: DTO/entity mapping (`UserMapper`).
- `repository/`: Spring Data JPA repositories.
- `security/`: JWT generation/validation, authentication filter, entry point and
  user details service.
- `service/`: business logic and integration orchestration (`UserService`,
  `MqttService`).

Resources:

- `src/main/resources/application.properties`: application configuration.
- `src/main/resources/db/changelog/`: Liquibase master changelog and changes.
- Schema `CD`, table `TCD01_USR` for users.

## Main endpoints

| Method | Path | Auth | Description |
| --- | --- | --- | --- |
| POST | `/api/auth/register` | Public | Register user and return JWT |
| POST | `/api/auth/login` | Public | Login and return JWT |
| GET | `/user` | Bearer JWT | List users |
| POST | `/api/mqtt/publish?topic=...&message=...` | Bearer JWT | Publish MQTT message |

Other public endpoints: `/swagger-ui/**`, `/v3/api-docs/**`, `/h2-console/**`,
`/actuator/health/**`, `/actuator/info`, `/actuator/prometheus`.

Errors: `401` authentication, `400` validation, `503` MQTT broker unavailable,
`500` unexpected error.

## MQTT integration

- `MqttConfig` builds an **unconnected** `MqttClient`, `MqttConnectOptions` and a
  dedicated `TaskScheduler`. Optional credentials come from `mqtt.username` /
  `mqtt.password` (`MQTT_USERNAME` / `MQTT_PASSWORD`).
- `MqttService` connects after application startup, retries with exponential
  backoff from `1s` to `30s`, resubscribes after reconnect and retries failed
  subscriptions.
- `publish()` throws when the client is disconnected; `MqttTestController`
  translates MQTT failures to `503 Service Unavailable`.
- Broker unavailable must not prevent application startup or JWT login.

## Testing

- Unit tests: `src/test/java/...`, JUnit 5 + Mockito.
- Integration tests: `src/integration-test/`, Cucumber + Spring Boot
  (`CucumberSpringConfiguration`, `CucumberHooks`, feature files under
  `src/integration-test/resources/features/`).
- In integration tests `MqttClient` and `TaskScheduler` are replaced with
  `@MockitoBean`.
- Filter Cucumber scenarios by tag: `.\gradlew.bat integrationTest -PcucumberTags="@mqtt"`.

## Style conventions

- Java 21, 4-space indentation, UTF-8, final newline.
- Constructor injection (`@RequiredArgsConstructor` or explicit constructor).
  Avoid field injection; `@Value` is acceptable for simple properties.
- Lombok is used for boilerplate (`@RequiredArgsConstructor`, `@Slf4j`).
- Code identifiers and test names in English; user-facing messages/README in
  Spanish.
- Use explicit DTOs and safe validation; avoid exposing JPA entities.
- Use SLF4J logging instead of `System.out` in new code.
- Secrets and credentials must not be hardcoded; use properties/environment
  variables.

## OpenCode skills and SDD workflow

Project skills live in `.opencode/skills/<id>/SKILL.md`:

- `java-architecture` — Clean Code, SOLID, design patterns, layering and DI.
- `java-api-security` — REST contracts, validation, error handling, JWT/security.
- `java-persistence` — JPA, repositories, transactions, Liquibase.
- `java-messaging` — MQTT/Paho lifecycle, resilience and asynchronous callbacks.
- `java-testing` — unit vs integration tests, Mockito, Cucumber.
- `sdd-workflow` — Spec-Driven Development methodology and spec structure.
- `git-conventional-commit` — Conventional Commits messages.

SDD commands live in `.opencode/commands/`:

- `/spec-feature <requisito>` — create `docs/specs/<feature>.md` from
  `docs/sdd/SPEC_TEMPLATE.md`, asking clarifying questions before writing code.
- `/implement-spec docs/specs/<feature>.md` — implement an approved spec using
  the Java skills.
- `/verify-spec docs/specs/<feature>.md` — verify AC against tests, run Gradle
  commands and report compliance.

Workflow: Idea -> `/spec-feature` -> review/approve spec (`Approved`) ->
`/implement-spec` -> `/verify-spec` -> commit with `git-conventional-commit`.
Templates and guide live in `docs/sdd/SPEC_TEMPLATE.md` and
`docs/sdd/WORKFLOW.md`; specs are versioned in `docs/specs/`.

## Gotchas

- H2 is in-memory: schema is recreated by Liquibase on each startup.
- `application.properties` uses `MQTT_BROKERURL` / `MQTT_TOPIC` via properties
  `mqtt.brokerUrl` / `mqtt.topic`; optional credentials come from
  `MQTT_USERNAME` / `MQTT_PASSWORD` (`mqtt.username` / `mqtt.password`).
- Do not reintroduce blocking `client.connect()` in `MqttConfig` bean creation.
- Tests must not require a real MQTT broker.
- Docker Compose stack and observability config live under `ops/`; backend image
  is published to `quay.io/jorvacode/control-device-app`.
