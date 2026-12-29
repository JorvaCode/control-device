---
description: Implementa una spec aprobada aplicando las skills Java del proyecto
---

Implementa la especificación indicada aplicando la metodología SDD y las skills
del proyecto.

Spec: $ARGUMENTS

Pasos obligatorios:

1. Si no se indica ninguna ruta, busca la spec adecuada en `docs/specs/` o pide
   al usuario que indique `docs/specs/<feature>.md`. Si la spec no existe o no
   está aprobada (`Estado` distinto de `Approved` o `In Progress`), pídelo antes
   de escribir código.
2. Carga las skills `sdd-workflow`, `java-architecture`, `java-api-security`,
   `java-persistence`, `java-messaging` y `java-testing` según apliquen (puedes
   leer los `SKILL.md` en `.opencode/skills/`).
3. Lee la spec completa, `AGENTS.md` y los archivos cercanos para respetar la
   arquitectura por paquetes, DTOs, mapper, inyección por constructor,
   `GlobalExceptionHandler`, configuración y tests.
4. Implementa únicamente lo que cubre la spec, en este orden:
   - Migraciones Liquibase y entidades (`entity/`).
   - Modelos/DTOs, validaciones y utilidades puras.
   - Repositorios (`repository/`).
   - Servicios con reglas de negocio, transacciones e integraciones aisladas.
   - Controladores delgados, mappers y configuración de seguridad/API.
   - Configuración MQTT/integraciones externas con resiliencia si lo requiere
     la spec.
   - Tests unitarios en `src/test/java` e integración Cucumber en
     `src/integration-test/`.
5. No cambies lógica ni archivos fuera del plan de la spec. Si encuentras una
   ambigüedad o un requisito no cubierto, actualiza la spec o pregunta antes de
   improvisar.
6. Ejecuta como mínimo `.\gradlew.bat test` y `.\gradlew.bat integrationTest`;
   ejecuta los tests afectados durante el desarrollo y `.\gradlew.bat bootJar`
   al finalizar. No ocultes errores.
7. Al terminar, resume: archivos creados/modificados, desviaciones respecto a la
   spec (idealmente ninguna), y recuerda ejecutar
   `/verify-spec docs/specs/<feature>.md` para la validación completa.
