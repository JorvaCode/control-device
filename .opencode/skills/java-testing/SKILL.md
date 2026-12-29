---
name: java-testing
description: Escribe y revisa tests unitarios JUnit 5 + Mockito e integración Cucumber/Spring Boot en control-device. Actívala al crear tests, corregir suites, mockear dependencias o validar criterios de aceptación.
---

# Java Testing (Unitarios JUnit/Mockito + Integración Cucumber)

## Runner y comandos

- **Unitarios:** JUnit 5 + Mockito + AssertJ (vía `spring-boot-starter-test`) en
  `src/test/java/com/control/...`.
- **Integración:** Cucumber 7 + Spring Boot en `src/integration-test/java/...`
  con features en `src/integration-test/resources/features/`.
- Comandos:
  ```powershell
  .\gradlew.bat test                                      # solo unitarios
  .\gradlew.bat integrationTest                           # solo Cucumber
  .\gradlew.bat check                                     # unitarios + integración
  .\gradlew.bat integrationTest -PcucumberTags="@mqtt"    # filtrar escenarios
  .\gradlew.bat test --tests "com.control.service.MqttServiceTest"
  .\gradlew.bat bootJar
  ```
- No hay JaCoCo configurado actualmente; no inventes tareas de cobertura.

## Separación estricta

### Unitarios (`src/test/java`)

- Aíslan **una sola pieza**. Nunca levantan el contexto completo de Spring salvo
  tests de carga (`DeviceApplicationTests`) o tests de slice justificados
  (`@WebMvcTest`, `@DataJpaTest` si aplica).
- Patrones reales del proyecto:
  - `@ExtendWith(MockitoExtension.class)` + `@Mock` + `@InjectMocks` o
    constructor explícito (`MqttServiceTest`, `UserServiceTest`).
  - `@WebMvcTest` + `@AutoConfigureMockMvc` + `@MockitoBean` para controladores
    (`MqttTestControllerTest`, `AuthControllerTest`, `UserControllerTest`).
  - `ReflectionTestUtils.setField` para propiedades `@Value` en tests unitarios.
  - `ArgumentCaptor` para capturar mensajes/DTOs y verificar payload, QoS, etc.
  - `assertThatThrownBy(...).isSameAs(...)` / `assertThatThrownBy(...).isInstanceOf...`
    para excepciones.
  - `MockedConstruction` cuando se necesita interceptar `new MqttClient(...)`
    (`MqttConfigTest`).
  - Mocks de infraestructura: `MqttClient`, `TaskScheduler`, repositorios,
    `PasswordEncoder`, `JwtTokenProvider`, etc.
- Nombres descriptivos con patrón
  `metodo_escenario_shouldResultado` o `should...` y estructura
  Arrange-Act-Assert.
- Verificar comportamiento observable (resultado, llamada esperada, excepción),
  no detalles internos innecesarios.
- No usar `Thread.sleep`; para tiempo/backoff usar captura de `Instant`/mocks y
  aserciones con rangos razonables.

### Integración (`src/integration-test`)

- Flujo real completo: HTTP -> Spring Security/JWT -> Controller -> Service ->
  Repository -> H2/Liquibase.
- Cucumber con Spring Boot:
  - `CucumberSpringConfiguration` usa
    `@SpringBootTest(webEnvironment = RANDOM_PORT)`.
  - Fronteras externas mockeadas con `@MockitoBean` (`MqttClient`,
    `TaskScheduler`); no requieren broker real.
  - `CucumberHooks` limpia `UserRepository`, resetea mocks y `ScenarioContext`
    antes de cada escenario.
  - Steps en `com.control.cucumber.steps` usando `ApiClient` y
    `ScenarioContext`; features en inglés y tags por dominio (`@auth`, `@user`,
    `@mqtt`).
  - Verificar status HTTP, body, token, interacciones con mocks y estado real de
    base de datos.
- No mockear el servicio/controlador que se está probando en integración; solo
  fronteras externas.

## Determinismo y limpieza

- Cada test crea su propio estado y no depende del orden de ejecución.
- Reiniciar mocks/estado en `@BeforeEach` o `CucumberHooks`; no compartir
  estado mutable entre tests.
- Fijar datos concretos (usuarios, topics, mensajes) y usar helpers/fixtures
  cuando se repitan.
- Completar `Mono`/`Flux`/`CompletableFuture` si se usan; no dejar hilos/tareas
  colgando.
- Tests de tiempo deben tolerar variaciones de reloj sin volverse frágiles.

## Trazabilidad con la spec

- Cada `AC-*` de `docs/specs/<feature>.md` debe tener al menos un test que lo
  cubra; indicar el test en la tabla de verificación.
- Si un AC no se puede testear, justificarlo en la spec/verificación.

## Checklist antes de terminar

1. Unitarios aislados con Mockito/AssertJ y nombres descriptivos.
2. Integración Cucumber sin dependencias externas reales (broker mockeado).
3. `@BeforeEach`/hooks limpian estado; sin `Thread.sleep` ni tests frágiles.
4. Cada AC de la spec cubierto por un test concreto.
5. `.\gradlew.bat test`, `.\gradlew.bat integrationTest`, `.\gradlew.bat check`
   y `.\gradlew.bat bootJar` en verde.
