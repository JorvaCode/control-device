---
name: sdd-workflow
description: Metodología Spec-Driven Development para redactar, aprobar e implementar especificaciones técnicas antes de escribir código en control-device (Java/Spring Boot). Actívala al crear specs en docs/specs, usar /spec-feature, /implement-spec o /verify-spec, o planificar una funcionalidad nueva.
---

# SDD Workflow (Spec-Driven Development)

## Principio

Ninguna funcionalidad se implementa sin una especificación aprobada en
`docs/specs/<nombre-feature>.md`. La spec es la fuente de verdad de alcance,
contratos y criterios de aceptación; el código y los tests deben poder trazarse
contra ella.

## Fases

1. **Idea -> Spec (`/spec-feature <requisito>`)**
   - Analiza el proyecto real (`AGENTS.md`, skills, código y migraciones
     existentes más cercanas).
   - Si falta contexto (endpoints, DTOs, validaciones, persistencia, seguridad,
     errores, alcance), pregunta antes de asumir nada. No escribas código en esta
     fase.
   - Crea `docs/specs/<kebab-case>.md` siguiendo `docs/sdd/SPEC_TEMPLATE.md` con
     estado `Draft`.
   - El desarrollador revisa y aprueba la spec (estado `Approved`).
2. **Implementación (`/implement-spec docs/specs/<feature>.md`)**
   - Solo sobre specs `Approved` o `In Progress`.
   - Aplica las skills `java-architecture`, `java-api-security`,
     `java-persistence`, `java-messaging` y `java-testing` según aplique.
   - Implementa en el orden: migraciones/entidades -> DTOs -> repositorios ->
     servicios -> controladores/seguridad -> configuración -> tests.
   - No salgas del alcance de la spec; si detectas un hueco, actualiza la spec o
     pregunta antes de improvisar.
3. **Verificación (`/verify-spec docs/specs/<feature>.md`)**
   - Comprueba AC-1..AC-N contra tests unitarios e integración.
   - Ejecuta `./gradlew test`, `./gradlew integrationTest`, `./gradlew check` y
     `./gradlew bootJar`.
   - Entrega informe de cumplimiento y actualiza el estado de la spec a
     `Implemented` solo si todo pasa.

## Estructura obligatoria de una spec

Toda spec debe contener estas secciones (plantilla en `docs/sdd/SPEC_TEMPLATE.md`):

1. **Contexto y objetivo** — problema, valor, en alcance y fuera de alcance.
2. **Requisitos funcionales** — lista numerada `RF-1`, `RF-2`, ...
3. **Contratos de datos e interfaces** — entidades/tablas, migraciones, DTOs,
   métodos de servicio, contratos HTTP (método, ruta, request, response, errores),
   topics MQTT y propiedades de configuración.
4. **Casos borde, errores y seguridad** — validaciones, códigos HTTP, auth JWT,
   transacciones, caídas de integraciones, observabilidad.
5. **Plan de archivos** — tabla con acción (crear/modificar), ruta exacta en
   `src/main/java`, `src/main/resources`, `src/test/java` o `src/integration-test`
   y propósito. Incluye migraciones Liquibase y tests.
6. **Criterios de aceptación** — `AC-1`, `AC-2`, ... verificables mediante tests
   (formato Given/When/Then o expectativa explícita). Cada AC debe indicar al
   menos el test que lo cubre.
7. **Plan de pruebas** — specs unitarios (JUnit/Mockito) e integración (Cucumber)
   a crear/actualizar y comandos Gradle.
8. **Decisiones y riesgos** — supuestos, alternativas descartadas, dependencias
   externas pendientes.
9. **Verificación** — sección rellenada durante `/verify-spec` con resultados
   reales y tabla de AC.

## Reglas de redacción

- Escribe criterios **observables y comprobables**; evita "funciona bien" o
  "es rápido".
- Prefiere datos concretos: nombres de endpoint, payload de ejemplo, códigos HTTP,
  mensajes de error esperados, topics MQTT, propiedades y tablas.
- Separa claramente **requisitos** de **decisiones de implementación**.
- Mantén el alcance explícito ("fuera de alcance") para evitar creep.
- Usa los contratos y patrones existentes (`BaseEntity`, `GlobalExceptionHandler`,
  `ErrorResponse`, `SecurityConfig`, `MqttConfig`/`MqttService`, `application.properties`).
- Las specs viven versionadas en el repo: `docs/specs/<feature>.md`.

## Skills relacionadas

- `java-architecture` — Clean Code, SOLID, patrones, capas e inyección.
- `java-api-security` — REST, DTOs, validación, errores, JWT.
- `java-persistence` — JPA, repositorios, transacciones, Liquibase.
- `java-messaging` — MQTT/Paho, resiliencia, callbacks.
- `java-testing` — JUnit/Mockito y Cucumber.
- `git-conventional-commit` — mensajes de commit al cerrar la tarea.

## Comandos

- `/spec-feature <requisito>` — crea la especificación.
- `/implement-spec docs/specs/<feature>.md` — implementa una spec aprobada.
- `/verify-spec docs/specs/<feature>.md` — valida AC, tests y build.

## Checklist de calidad SDD

- [ ] La spec existe, está aprobada y no tiene ambigüedades bloqueantes.
- [ ] Cada `RF` y `AC` tiene trazabilidad con tests concretos.
- [ ] El plan de archivos respeta la arquitectura de paquetes del proyecto.
- [ ] El alcance no incluye cambios no pedidos.
