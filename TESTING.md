# Integration tests with Cucumber

This project keeps unit tests and Cucumber integration tests in separate source sets.

## Structure

```text
src/integration-test/java/com/control/cucumber/
  CucumberIntegrationTest.java          JUnit Platform suite that runs the Cucumber engine
  CucumberSpringConfiguration.java      Full Spring Boot context on a random port (MQTT client and TaskScheduler mocked)
  CucumberHooks.java                    Database cleanup and mock reset before each scenario
  context/ScenarioContext.java          Token and HTTP response shared by the steps
  support/ApiClient.java                HTTP helper built on TestRestTemplate
  steps/                                English step definitions
src/integration-test/resources/
  junit-platform.properties             Glue package, plugins and reports
  features/                             Gherkin features
```

## Execution

```powershell
# Only Cucumber integration tests
.\gradlew.bat integrationTest

# Only the existing unit tests
.\gradlew.bat test

# Unit tests + integration tests
.\gradlew.bat check

# Filter scenarios by tag (@auth, @user or @mqtt)
.\gradlew.bat integrationTest -PcucumberTags="@auth"
```

## Reports

- Cucumber HTML: `build/reports/cucumber/cucumber.html`
- Cucumber JSON: `build/reports/cucumber/cucumber.json`
- Gradle test report: `build/reports/tests/integrationTest/index.html`

## Notes

- Tests start the real application with `@SpringBootTest(webEnvironment = RANDOM_PORT)` and call it over HTTP, so security filters, JWT, controllers, services, JPA and Liquibase are exercised.
- `MqttClient` and `TaskScheduler` are replaced with `@MockitoBean`, so no MQTT broker is required. The publish scenarios verify the interaction with the mock.
- MQTT scenarios cover publishing while the broker is unavailable: the API keeps working (login returns **200**) and `POST /api/mqtt/publish` returns **503** with `MQTT broker unavailable, retry later`; once the broker recovers, publishing returns **200** again.
- The `TCD01_USR` table is cleaned before every scenario, so scenarios are independent.
- Unauthenticated requests now return **401** through `JwtAuthenticationEntryPoint`.
- Bean validation errors (for example, an invalid email) now return **400** through `GlobalExceptionHandler`.

For the full SDD workflow (specs, implementation and verification), see [docs/sdd/WORKFLOW.md](docs/sdd/WORKFLOW.md) and [AGENTS.md](AGENTS.md).

## Continuous integration

The GitHub Actions workflow `.github/workflows/ci.yml` runs on every push and pull request:

1. Checks out the repository and installs JDK 21.
2. Runs the unit tests with `./gradlew test`.
3. Runs the Cucumber integration tests with `./gradlew integrationTest`.
4. Uploads the Cucumber and Gradle reports as the `test-reports` artifact.

## Container image

The `Dockerfile` is a single-stage image based on
`eclipse-temurin:21-jre-alpine`, pinned by digest. The Spring Boot jar is built
before the image, so the build context only needs `build/libs/device-*.jar`:

```powershell
.\gradlew.bat bootJar
docker build --build-arg APP_VERSION=0.0.1-SNAPSHOT -t control-device-app:latest .
```

The image runs as the non-root `appuser` (UID 10001) and exposes port 8080.

### Publishing to Quay.io

When a pull request is merged into `main` (or the workflow is dispatched
manually on `main`), the `publish-image` job runs after the test job succeeds:

1. Builds the application jar with `./gradlew bootJar`.
2. Reads the version from Gradle (`0.0.1-SNAPSHOT` by default).
3. Builds the image with the `APP_VERSION`, `CI_REPOSITORY` and `CI_SHA` build
   arguments, which populate the OCI labels.
4. Pushes it to `quay.io/jorvacode/control-device-app` with these tags:
   - `latest`
   - the full Git commit SHA (`${{ github.sha }}`)

The job authenticates with the repository secrets `QUAY_USERNAME` and
`QUAY_PASSWORD`. The Quay repository must exist beforehand and those
credentials must have write access to it.
