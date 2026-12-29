# <Nombre de la funcionalidad>

| Campo        | Valor                                                   |
| ------------ | ------------------------------------------------------- |
| Feature      | `<kebab-case>`                                          |
| Estado       | `Draft` \| `Approved` \| `In Progress` \| `Implemented` |
| Fecha        | `YYYY-MM-DD`                                            |
| Autor        | `<nombre>`                                              |
| Specs afines | `<enlaces opcionales>`                                  |

> Estados: `Draft` (en redacción) -> `Approved` (lista para implementar) ->
> `In Progress` (implementando/verificando) -> `Implemented` (AC verificados).

## 1. Contexto y objetivo

- **Problema / necesidad:** <qué dolor resuelve y para quién>
- **Objetivo:** <resultado medible esperado>
- **En alcance:** <lista breve>
- **Fuera de alcance:** <lista explícita para evitar creep>

## 2. Requisitos funcionales

- **RF-1:** <comportamiento observable>
- **RF-2:** <comportamiento observable>
- **RF-3:** <...>

## 3. Contratos de datos e interfaces

### Entidades y persistencia

- Tabla(s) y migración Liquibase prevista:
  `src/main/resources/db/changelog/changes/<archivo>.yaml`
- Entidades: `com.control.entity.<Entidad>` (extiende `BaseEntity` si aplica).
- Repositorios: `com.control.repository.<Entidad>Repository`.

### DTOs y modelos

Ruta prevista: `src/main/java/com/control/dto/<Nombre>.java`

```java
public record ExampleRequest(
        @NotBlank String field) {
}
```

### Servicios e interfaces

- Servicio/ruta: `com.control.service.<Nombre>Service`
- Métodos públicos y excepciones esperadas:
  - `ExampleResponse method(ExampleRequest request) throws ...`
- Dependencias inyectadas por constructor:
  - `<Repositorio>`, `<OtroServicio>`, `<Configuración>`.

### Contratos HTTP

| Método | Endpoint            | Request           | Response OK                    | Errores esperados |
| ------ | ------------------- | ----------------- | ------------------------------ | ----------------- |
| POST   | `/api/example`      | `ExampleRequest`  | `200`/`201` `ExampleResponse`  | `400`, `401`, `403`, `404`, `503`, `500` |

Indicar auth requerida, validaciones y forma del error (`ErrorResponse` /
`GlobalExceptionHandler`).

### Contratos MQTT / externos (si aplica)

- Broker/configuración: propiedades o variables de entorno.
- Topic(s), payload, QoS y comportamiento ante fallos/reconexión.
- Adapter/servicio que encapsula la integración externa.

### Configuración

- Propiedades nuevas en `application.properties` con valor por defecto seguro.
- Variables de entorno equivalentes.

## 4. Casos borde, errores y seguridad

- **Validaciones:** <campos obligatorios, formato, longitudes, mensajes exactos>
- **Errores HTTP:** tratamiento esperado (`400`, `401`, `403`, `404`, `409`,
  `503`, `500`) y cuerpo de error.
- **Seguridad:** endpoints públicos/protegidos, roles si aplican, datos
  sensibles que no deben exponerse.
- **Persistencia:** duplicados, transacciones, concurrencia, datos inválidos.
- **Integraciones externas:** timeout, caída, reintentos, reconexión,
  idempotencia si aplica.
- **Observabilidad:** logs, métricas o health checks si aplica.

## 5. Plan de archivos

| Acción    | Ruta                                                                 | Propósito |
| --------- | -------------------------------------------------------------------- | --------- |
| Crear     | `src/main/java/com/control/.../<Archivo>.java`                       | ... |
| Modificar | `src/main/java/com/control/.../<Archivo>.java`                       | ... |
| Crear     | `src/main/resources/db/changelog/changes/<archivo>.yaml`             | ... |
| Modificar | `src/main/resources/db/changelog/db.changelog-master.yaml`           | ... |
| Modificar | `src/main/resources/application.properties`                          | ... |
| Crear     | `src/test/java/com/control/.../<Archivo>Test.java`                   | Unitario |
| Crear     | `src/integration-test/java/com/control/cucumber/steps/...Steps.java` | Integración |
| Crear/Modificar | `src/integration-test/resources/features/<feature>.feature`    | Escenarios |

## 6. Criterios de aceptación

Cada criterio debe ser verificable por tests y trazable a al menos un test.

- **AC-1 (unitario):** Given <estado inicial>, When <acción>, Then <resultado observable>.
  - Cubierto por: `src/test/java/.../<Archivo>Test.java` - `metodo_escenario_should...`
- **AC-2 (integración):** Given <flujo completo>, When <interacción real por HTTP>,
  Then <código HTTP / cuerpo / estado observable>.
  - Cubierto por: `src/integration-test/resources/features/<feature>.feature` -
    `<escenario>`
- **AC-3 (error/edge case):** Given <broker caído / dato inválido / sin token>,
  When <acción>, Then <respuesta concreta>.
  - Cubierto por: `<test concreto>`

## 7. Plan de pruebas

- **Unitarios (`src/test/java/...`):** <listado de casos, dependencias mockeadas
  con Mockito, verificación de excepciones y límites>.
- **Integración (`src/integration-test/...`):** <escenarios Cucumber, fronteras
  externas mockeadas con `@MockitoBean`, sin broker real>.
- **Comandos:** `./gradlew test`, `./gradlew integrationTest`,
  `./gradlew check`, `./gradlew bootJar`.
- Cobertura: actualmente no hay JaCoCo configurado; no inventar tareas.

## 8. Decisiones y riesgos

- **Supuestos:** <...>
- **Alternativas descartadas:** <...>
- **Riesgos / dependencias externas:** <broker, BD, contratos pendientes, ...>

## 9. Verificación

> Rellena esta sección durante `/verify-spec`.

- **Fecha:** `YYYY-MM-DD`
- **Tests unitarios:** `<resultado>`
- **Tests integración:** `<resultado>`
- **Check:** `<resultado>`
- **Build (`bootJar`):** `<resultado>`

| AC   | Estado (Cumple / No cumple / Parcial) | Tests que lo cubren | Evidencia |
| ---- | ------------------------------------- | ------------------- | --------- |
| AC-1 | <...>                                 | <...>               | <...>     |
