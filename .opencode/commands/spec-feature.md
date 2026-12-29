---
description: Genera una especificación SDD en docs/specs a partir de un requisito de negocio
---

Actúa como Staff Backend Architect. Carga la skill `sdd-workflow` y sigue su
metodología para convertir el siguiente requisito en una especificación técnica:

Requisito: $ARGUMENTS

Pasos obligatorios:

1. Si `$ARGUMENTS` está vacío o es demasiado genérico, pide al usuario que
   describa la funcionalidad y no continúes hasta tenerla.
2. Lee `AGENTS.md`, `docs/sdd/WORKFLOW.md`, `docs/sdd/SPEC_TEMPLATE.md` y el
   código/migraciones existentes más cercanos en `src/main/java/com/control/` y
   `src/main/resources/db/changelog/` para reutilizar patrones reales
   (`BaseEntity`, `GlobalExceptionHandler`, `ErrorResponse`, `SecurityConfig`,
   `MqttConfig`/`MqttService`, `application.properties`, testing unitario +
   Cucumber).
3. Deriva un nombre kebab-case para la feature (ej. `password-recovery`,
   `user-profile`, `mqtt-broker-resilience`) y la ruta
   `docs/specs/<nombre>.md`.
4. Antes de escribir la spec, si falta contexto relevante (endpoints, contratos
   HTTP, DTOs, validaciones, reglas de negocio, tablas/migraciones, seguridad,
   errores esperados, topics MQTT, alcance fuera de scope), formula preguntas
   aclaratorias concretas y espera respuesta. No implementes código ni crees
   archivos de la app en esta fase.
5. Cuando tengas suficiente información, crea o actualiza `docs/specs/<nombre>.md`
   usando exactamente la estructura de `docs/sdd/SPEC_TEMPLATE.md`:
   contexto/objetivo, requisitos funcionales (`RF-*`), contratos de datos e
   interfaces, casos borde/errores/seguridad, plan de archivos con rutas exactas,
   criterios de aceptación verificables (`AC-*`) mapeados a tests unitarios e
   integración, y plan de pruebas.
6. Marca el estado como `Draft` (o `Proposed`) en la cabecera de la spec.
7. Termina mostrando un resumen de la spec creada, las preguntas resueltas o
   pendientes y el siguiente paso sugerido:
   `/implement-spec docs/specs/<nombre>.md` tras aprobar la spec.
