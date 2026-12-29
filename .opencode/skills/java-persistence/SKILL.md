---
name: java-persistence
description: Implementa y revisa entidades JPA, repositorios Spring Data, transacciones y migraciones Liquibase en control-device. Actívala al crear o modificar entity, repository, services transaccionales, changelogs o esquema de base de datos.
---

# Java Persistence (JPA, Transacciones y Liquibase)

## Cuándo usarla

- Crear o modificar entidades en `src/main/java/com/control/entity/`.
- Añadir repositorios en `repository/`.
- Cambiar el esquema o datos en `src/main/resources/db/changelog/`.
- Revisar transacciones y acceso a datos en servicios.

## Entidades y modelo

- Entidades JPA en `com.control.entity/`, con anotaciones explícitas cuando
  aporten claridad (`@Entity`, `@Table`, columnas).
- Extender `BaseEntity` para auditoría (campos de creación/actualización y
  usuario) igual que `User`.
- No usar entidades JPA como DTO de request/response.
- Igualdad/hashCode y `toString` sin datos sensibles; evitar `toString` con
  relaciones perezosas problemáticas.
- Campos sensibles (contraseña) no se serializan en DTOs.

## Repositorios

- Spring Data JPA en `com.control.repository/`.
- Métodos expresivos y derivados cuando sean suficientes; usar `@Query` solo
  cuando aporte claridad o rendimiento.
- El repositorio no contiene lógica de negocio.
- Manejar ausencias con `Optional`/valores explícitos y excepciones de dominio
  claras.

## Transacciones y servicios

- Las operaciones de escritura se demarcan en servicios con `@Transactional`.
- Lecturas con `@Transactional(readOnly = true)` cuando aplique.
- Mantener transacciones cortas: no llamar a integraciones externas (MQTT,
  HTTP) dentro de una transacción si se puede evitar.
- Controlar duplicados/constraints y traducirlos a errores claros (`400`/`409`
  según spec), sin filtrar errores SQL.
- Evitar lazy loading fuera de la sesión; mapear a DTO dentro del servicio o
  garantizar la carga necesaria.

## Liquibase

- El esquema actual está en `src/main/resources/db/changelog/`:
  - `db.changelog-master.yaml` incluye los changelogs.
  - `changes/create-schema-cd.yaml` crea el esquema `CD`.
  - `changes/db.changelog-TCD01_USR.yaml` crea `TCD01_USR`.
  - `changes/db.changelog-initialize.yaml` contiene inicializaciones.
- Todo cambio de esquema debe ir en un **nuevo** changelog y añadirse al master;
  no modificar changelogs existentes ya aplicados en entornos reales.
- Nombres descriptivos y acordes al proyecto (`db.changelog-<TABLA>.yaml`).
- Incluir constraints, índices, tipos y valores por defecto razonables; mantener
  compatibilidad con H2 (desarrollo/tests) y evitar SQL propietario innecesario.
- La base es H2 en memoria en desarrollo: se recrea en cada arranque mediante
  Liquibase.

## Tests de persistencia

- Unitarios de servicio con repositorios mockeados por defecto.
- Si se añade un test JPA real, marcarlo claramente y usar el contexto de test
  adecuado sin depender de estado compartido entre tests.
- Para migraciones, validar que la aplicación arranca (`@SpringBootTest`) y que
  las operaciones de repositorio funcionan.

## Checklist antes de terminar

1. Entidad en `entity/` y DTO separado; sin entidad en controller.
2. Migración Liquibase nueva registrada en master; changelogs antiguos intactos.
3. Transacciones en servicios y sin integraciones externas dentro de transación.
4. Repositorios sin lógica de negocio y consultas claras.
5. Errores de duplicado/constraint manejados sin exponer detalles internos.
6. Tests actualizados y `./gradlew test` / `./gradlew integrationTest` en verde.
