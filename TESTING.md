# Integration tests with Cucumber

This project keeps unit tests and Cucumber integration tests in separate source sets.

## Structure

```text
src/integrationTest/java/com/control/cucumber/
  CucumberIntegrationTest.java          JUnit Platform suite that runs the Cucumber engine
  CucumberSpringConfiguration.java      Full Spring Boot context on a random port (MQTT client mocked)
  CucumberHooks.java                    Database cleanup and mock reset before each scenario
  context/ScenarioContext.java          Token and HTTP response shared by the steps
  support/ApiClient.java                HTTP helper built on TestRestTemplate
  steps/                                English step definitions
src/integrationTest/resources/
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
- `MqttClient` is replaced with a `@MockitoBean`, so no MQTT broker is required. The publish scenarios verify the interaction with the mock.
- The `TCD01_USR` table is cleaned before every scenario, so scenarios are independent.
- Unauthenticated requests now return **401** through `JwtAuthenticationEntryPoint`.
- Bean validation errors (for example, an invalid email) now return **400** through `GlobalExceptionHandler`.

## Continuous integration

The GitHub Actions workflow `.github/workflows/ci.yml` runs on every push and pull request:

1. Checks out the repository and installs JDK 21.
2. Runs the unit tests with `./gradlew test`.
3. Runs the Cucumber integration tests with `./gradlew integrationTest`.
4. Uploads the Cucumber and Gradle reports as the `test-reports` artifact.

