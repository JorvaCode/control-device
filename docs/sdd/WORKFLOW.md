# Flujo Spec-Driven Development (SDD)

Manual rápido para desarrollar funcionalidades en `control-device` con OpenCode
usando especificaciones, skills y comandos reutilizables.

## Fases

```text
Idea / requisito
      │
      ▼
/spec-feature <requisito> ──► docs/specs/<feature>.md (Draft)
      │                         │
      │  preguntas aclaratorias │  revisión y aprobación
      ▼                         ▼
   (si falta contexto)     Spec Approved
                                │
                                ▼
/implement-spec docs/specs/<feature>.md
      │
      ▼
Implementación + tests (skills Java)
      │
      ▼
/verify-spec docs/specs/<feature>.md
      │
      ├─ test → integrationTest → check → bootJar
      │
      ▼
Informe de cumplimiento AC + spec en Implemented
```

## Qué usar en cada fase

| Fase              | Acción del desarrollador                  | Comando / plantilla                       | Resultado                                                                 |
| ----------------- | ----------------------------------------- | ----------------------------------------- | ------------------------------------------------------------------------- |
| 1. Idea           | Describe el requisito en lenguaje natural | `/spec-feature <requisito>`               | Preguntas aclaratorias si falta contexto y spec en `docs/specs/<feature>.md` |
| 2. Spec           | Revisa y corrige la spec; apruébala       | `docs/sdd/SPEC_TEMPLATE.md` (plantilla)   | Spec con estado `Approved`                                                |
| 3. Implementación | Pide implementar la spec aprobada         | `/implement-spec docs/specs/<feature>.md` | Código + tests según las skills Java                                      |
| 4. Verificación   | Pide la validación completa               | `/verify-spec docs/specs/<feature>.md`    | Informe AC, resultados de Gradle y spec en `Implemented`                  |
| 5. Cierre         | Prepara el commit                         | Skill `git-conventional-commit`           | Mensaje Conventional Commits                                              |

## Ejemplo práctico: "Recuperar contraseña"

1. Lanza:

   ```text
   /spec-feature Recuperar contraseña: endpoint para solicitar restablecimiento
   por email, token con expiración y manejo de errores sin revelar si el email existe
   ```

2. OpenCode leerá `AGENTS.md`, las skills y el código existente de
   `AuthController`, `UserService` y `SecurityConfig`, y creará
   `docs/specs/password-recovery.md` (o el nombre kebab acordado). Si faltan datos
   (contrato HTTP, expiración, almacenamiento del token, respuesta de error), hará
   preguntas antes de escribir código.
3. Revisa la spec: requisitos `RF-*`, contratos HTTP/DTOs, casos borde, plan de
   archivos, criterios `AC-*` y plan de pruebas. Cuando esté correcta, cambia el
   estado a `Approved`.
4. Implementa:

   ```text
   /implement-spec docs/specs/password-recovery.md
   ```

   Esperado: DTOs en `dto/`, lógica en `UserService`/servicio de dominio,
   endpoint en `AuthController`, migración Liquibase si hace falta, tests
   unitarios en `src/test/java/...` y escenario Cucumber si aplica.
5. Verifica:

   ```text
   /verify-spec docs/specs/password-recovery.md
   ```

   Debes obtener el informe AC y las suites de Gradle en verde. Solo entonces la
   spec pasa a `Implemented`.

## Ejemplo práctico: "Resiliencia MQTT"

1. Especificación:

   ```text
   /spec-feature Resiliencia MQTT: la aplicación debe iniciar y permitir login
   aunque el broker esté caído; reintentar con backoff, resuscribir al recuperar
   y devolver 503 al publicar mientras no haya conexión
   ```

2. Aprobar `docs/specs/mqtt-broker-resilience.md`.
3. Implementar con `/implement-spec docs/specs/mqtt-broker-resilience.md` aplicando
   `java-architecture`, `java-messaging`, `java-api-security` y `java-testing`.
4. Verificar con `/verify-spec docs/specs/mqtt-broker-resilience.md`: evidencia en
   `MqttConfigTest`, `MqttServiceTest`, `MqttTestControllerTest` y
   `mqtt.feature`.

## Reglas que OpenCode aplicará automáticamente

- **Arquitectura:** controladores delgados, servicios con reglas de negocio,
  repositorios para persistencia, DTOs separados de entidades, inyección por
  constructor y manejo centralizado de excepciones.
- **Clean Code y SOLID:** métodos pequeños, nombres claros, responsabilidad
  única, dependencias mediante abstracciones y patrones solo cuando aporten
  valor real.
- **Persistencia:** cambios de esquema mediante Liquibase, transacciones en
  servicios, entidades auditadas con `BaseEntity`.
- **API/Seguridad:** contratos HTTP explícitos, Bean Validation, códigos de
  estado correctos, JWT en endpoints protegidos y sin secretos hardcodeados.
- **Mensajería:** integración MQTT aislada, conexión no bloqueante, backoff,
  reconexión/resubscripción y `503` cuando el broker no está disponible.
- **Tests:** unitarios con JUnit 5 + Mockito en `src/test/java`, integración con
  Cucumber en `src/integration-test`, sin broker real.
- **Verificación:** `test → integrationTest → check → bootJar`.

## Skills y comandos disponibles

- Skills (`.opencode/skills/<id>/SKILL.md`):
  - `java-architecture`
  - `java-api-security`
  - `java-persistence`
  - `java-messaging`
  - `java-testing`
  - `sdd-workflow`
  - `git-conventional-commit`
- Comandos (`.opencode/commands/<nombre>.md`):
  - `/spec-feature <requisito>`
  - `/implement-spec docs/specs/<feature>.md`
  - `/verify-spec docs/specs/<feature>.md`

## Checklist de revisión de una spec

- [ ] Contexto, objetivo y "fuera de alcance" claros.
- [ ] `RF-*` numerados y sin ambigüedad.
- [ ] Contratos de datos, HTTP, servicios y configuración concretos.
- [ ] Casos borde, errores y seguridad definidos.
- [ ] Plan de archivos con rutas reales y tests asociados.
- [ ] Cada `AC-*` es verificable y tiene tests asociados.
- [ ] Estado actualizado (`Draft` -> `Approved` -> `In Progress` -> `Implemented`).
