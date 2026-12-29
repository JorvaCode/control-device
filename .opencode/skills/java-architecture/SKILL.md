---
name: java-architecture
description: Aplica Clean Code, principios SOLID, patrones de diseño, capas y buenas prácticas en Java 21/Spring Boot para control-device. Actívala al crear o modificar clases Java en src/main/java, configuraciones, servicios, controladores, mappers o al revisar arquitectura.
---

# Java Architecture (Clean Code, SOLID y Patrones)

## Cuándo usarla

- Crear o modificar cualquier clase en `src/main/java/com/control/`.
- Añadir servicios, configuración, mappers, excepciones o integraciones.
- Revisar si una implementación respeta la arquitectura del proyecto.

## Arquitectura real del proyecto

Flujo esperado:

```text
Controller -> Service -> Repository -> Entity/BD
     |            |-> Mapper/DTO
     |            |-> Integración externa (MQTT/otra)
     -> DTO request/response
```

Reglas de capa:

- **controller:** solo expone HTTP, valida parámetros/DTOs y delega en servicios.
  Sin lógica de negocio, acceso a repositorios ni `HttpClient`/cliente MQTT directo.
- **service:** orquesta reglas de negocio, transacciones y adaptadores externos.
- **repository:** acceso a datos con Spring Data JPA. Sin lógica de negocio.
- **entity:** modelo persistente con auditoría (`BaseEntity`). No se expone en
  respuestas HTTP.
- **dto:** contratos de entrada/salida explícitos y validados con Bean Validation.
- **mapper:** transformación entidad <-> DTO. Preferir MapStruct o mapper
  explícito y testeable.
- **exception:** errores de dominio/negocio y traducción centralizada en
  `GlobalExceptionHandler` + `ErrorResponse`.
- **config:** beans de infraestructura (`SecurityConfig`, `MqttConfig`,
  `PasswordEncoderConfig`, `OpenApiConfig`).
- **security:** filtros, tokens, user details y entry points.

## Clean Code

- Nombres en inglés para clases, métodos, variables y tests; descriptivos y sin
  abreviaturas ambiguas.
- Métodos pequeños con una sola responsabilidad y bajo nivel de anidación.
- Evitar duplicación; extraer utilidades puras o servicios cuando la lógica se
  repita.
- Evitar comentarios que repitan el código; comentar solo decisiones o reglas no
  obvias (Javadoc cuando aporte valor).
- Constantes para valores mágicos (`1_000L`, `30_000L`, códigos, claves).
- Usar `StandardCharsets.UTF_8`, tipos explícitos y evitar `null` innecesarios.
- Logs con SLF4J (`@Slf4j`); no añadir nuevos `System.out.println`.
- Manejar errores explícitamente; no silenciar excepciones con `catch` vacíos.
- Preferir inmutabilidad y `final` cuando sea razonable.

## SOLID

- **SRP:** una clase/un método con una razón para cambiar. Servicios de dominio
  concretos; utilidades puras separadas (mapper, validadores, formateadores).
- **OCP:** extender mediante nuevas clases/estrategias en lugar de acumular `if`
  o `switch` en servicios existentes.
- **LSP:** implementaciones de una interfaz deben respetar el contrato y no
  lanzar excepciones no declaradas ni cambiar semántica.
- **ISP:** interfaces pequeñas orientadas al consumidor; no crear interfaces
  gigantes ni abstraer sin necesidad real.
- **DIP:** depender de abstracciones cuando exista una frontera externa o
  variabilidad real. Inyectar dependencias por constructor (o
  `@RequiredArgsConstructor`), nunca `new` de colaboradores dentro de métodos.
  Evitar field injection (`@Autowired` en campos); `@Value` solo para
  propiedades simples o preferir `@ConfigurationProperties`.

## Patrones de diseño (cuando aportan valor)

- **Repository:** Spring Data JPA encapsula persistencia.
- **Service / Facade:** los servicios exponen una API de dominio y coordinan
  repositorios/adaptadores.
- **Adapter:** aisla integraciones externas (Paho MQTT, servicios externos)
  detrás de un servicio del proyecto; el dominio no depende de detalles del SDK.
- **Mapper / Assembler:** traduce DTO <-> entidad.
- **Strategy:** cuando existen variantes de comportamiento (p. ej. distintos
  proveedores/canales); evitar `if/else` crecientes.
- **Factory / Builder:** para creación compleja de objetos o configuración.
- **Chain of Responsibility:** filtros de seguridad o validaciones encadenadas
  cuando corresponda.
- **Observer / eventos Spring:** desacoplar efectos secundarios si no complica el
  flujo.

No introduzcas patrones por moda: si una función/clase sencilla resuelve el
problema con claridad y tests, es preferible. Nada de capas o interfaces vacías.

## Buenas prácticas específicas del proyecto

- Java 21: usar `record` para DTOs inmutables cuando encaje, `var` con moderación
  si mejora legibilidad, `Optional` en retornos de repositorio/servicio cuando
  represente ausencia real, streams solo si son más claros que un bucle.
- Spring Boot:
  - Transacciones en servicios (`@Transactional` / `@Transactional(readOnly = true)`).
  - Excepciones de negocio claras y mapeadas a códigos HTTP.
  - Propiedades con defaults seguros en `application.properties`; secretos por
    variable de entorno.
  - Evitar lógica de negocio en `@Configuration`.
  - Evitar estado mutable compartido en beans singleton; si es necesario,
    justificarlo y usar concurrencia segura (`volatile`, `Atomic*`, locks).
- No modificar archivos fuera del alcance de la spec.
- Añadir tests unitarios para lógica nueva/modificada (ver `java-testing`).

## Checklist antes de terminar

1. La clase está en el paquete/capa correcta y el controlador delega en servicio.
2. Dependencias por constructor; sin `new` de colaboradores ni field injection.
3. Sin lógica de negocio en entidades/controladores/repositorios.
4. Sin duplicación evidente ni métodos excesivamente largos/complejos.
5. Errores manejados y mapeados de forma consistente.
6. Sin `System.out`, secretos hardcodeados ni estado mutable inseguro.
7. Tests unitarios añadidos/actualizados y `./gradlew test` en verde.
