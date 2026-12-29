---
description: Verifica una spec contra su implementación, tests y build Gradle
---

Verifica la implementación de la especificación indicada y entrega un informe de
cumplimiento verificable.

Spec: $ARGUMENTS

Pasos obligatorios:

1. Si no se indica ruta, localiza la spec en `docs/specs/` o pide
   `docs/specs/<feature>.md`. Si no existe, indícalo y detente.
2. Carga las skills `sdd-workflow` y `java-testing` y lee la spec completa,
   especialmente los criterios de aceptación `AC-*` y el plan de pruebas.
3. Revisa cada `AC-*` contra la implementación real y sus tests:
   - Debe existir cobertura unitaria (JUnit 5 + Mockito, piezas aisladas) e
     integración (Cucumber + Spring Boot con fronteras externas mockeadas)
     según corresponda.
   - Crea o actualiza los tests que falten sin romper la separación entre
     `src/test/java` y `src/integration-test/`.
   - Si detectas un fallo de implementación o un requisito incumplido, corrígelo
     de forma mínima y trazable a la spec; si el cambio altera el alcance,
     actualiza la spec y avísalo.
4. Ejecuta, en este orden, y captura el resultado real de cada comando:
   - `.\gradlew.bat test`
   - `.\gradlew.bat integrationTest`
   - `.\gradlew.bat check`
   - `.\gradlew.bat bootJar`
5. Entrega un informe en Markdown con:
   - Tabla `AC | Estado (Cumple/No cumple/Parcial) | Tests que lo cubren | Evidencia`.
   - Resumen de resultados de tests unitarios, integración, check y build.
   - Lista de archivos creados/modificados.
   - Riesgos, deuda técnica o criterios no cubiertos.
6. Si y solo si todo está en verde y todos los AC se cumplen, actualiza el estado
   de la spec a `Implemented` y añade la fecha y el resumen de verificación en la
   sección de verificación de la spec. Si algo falla, mantenla en `In Progress`
   y explica exactamente qué falta.
