---
name: java-messaging
description: Implementa y revisa integraciones MQTT/Paho y otras integraciones externas resilientes en control-device. Actívala al modificar MqttConfig, MqttService, messaging, reintentos, conexión/reconexión, callbacks, publicación o endpoints de mensajería.
---

# Java Messaging (MQTT y Resiliencia)

## Cuándo usarla

- Modificar `config/MqttConfig.java`, `service/MqttService.java` o
  `controller/MqttTestController.java`.
- Añadir integraciones con brokers, colas o servicios externos.
- Revisar conexión, reconexión, suscripción, publicación y errores de
  disponibilidad.

## Principios del proyecto

- La aplicación debe arrancar aunque el broker MQTT esté caído; el login JWT y
  el resto de la API siguen funcionando.
- No conectar de forma bloqueante dentro de la creación de un bean Spring
  (`@Bean`); usar un gestor de ciclo de vida/scheduler propio.
- El cliente Paho y la configuración no se filtran a controladores ni dominio.
- Los errores de disponibilidad se traducen a respuesta HTTP `503` en el
  controlador; no devolver `500` genérico por broker caído.

## Configuración MQTT

- Propiedades en `application.properties`:
  - `mqtt.brokerUrl` (`MQTT_BROKERURL`)
  - `mqtt.topic` (`MQTT_TOPIC`)
  - `mqtt.username` / `mqtt.password` opcionales (`MQTT_USERNAME` / `MQTT_PASSWORD`)
- `MqttConfig` crea:
  - `MqttClient` **sin conectar**.
  - `MqttConnectOptions` con `cleanSession=true`, `automaticReconnect=false`
    (la reconexión la gestiona `MqttService`), timeouts razonables y credenciales
    solo si están configuradas.
  - `TaskScheduler` dedicado para reintentos.
- No hardcodear broker, topics ni credenciales.

## Ciclo de vida y resiliencia (`MqttService`)

- Registrar `MqttCallback` en `@PostConstruct` antes de iniciar intentos.
- Iniciar la conexión con `@EventListener(ApplicationReadyEvent.class)` y
  scheduler asíncrono.
- Reintentos con backoff exponencial (`1s` hasta `30s`) cuando falla conexión o
  suscripción.
- Al conectar correctamente, suscribirse al topic configurado con listener
  explícito (QoS 1).
- En `connectionLost`, marcar no suscrito, resetear backoff y programar
  reconexión.
- Al reconectar, resuscribir siempre (con `cleanSession=true` el broker no
  conserva suscripciones).
- Evitar duplicar tareas de reconexión y evitar bloqueos en el hilo de callback
  de Paho; usar el scheduler.
- `@PreDestroy` debe cancelar tareas pendientes.
- Registrar logs informativos/warn de conexión y fallos sin exponer
  credenciales.
- `publish(topic, message)`:
  - rechazar si el cliente no está conectado con
    `MqttException(REASON_CODE_CLIENT_NOT_CONNECTED)`,
  - publicar con QoS 1 y `StandardCharsets.UTF_8`.
- `MqttTestController` traduce `MqttException` a
  `503 Service Unavailable` con mensaje claro (`MQTT broker unavailable, retry later`).

## Mensajes como eventos/contratos

- Definir payload y topic en la spec; documentar QoS, formato (JSON/texto) y
  comportamiento ante mensajes inválidos.
- No ejecutar lógica de negocio pesada directamente en el callback; delegar en
  servicios cuando el procesamiento crezca.
- Si se necesita entrega garantizada de mensajes producidos durante caída, no
  improvisar: proponer outbox/cola en la spec (persistencia, reintentos,
  idempotencia, deduplicación).

## Tests de mensajería

- No usar un broker real en tests unitarios/integración.
- Unitarios con `MqttClient`, `MqttConnectOptions`, `TaskScheduler` mockeados:
  - conexión y suscripción correctas,
  - backoff ante fallos,
  - reintento de suscripción,
  - reconexión + resuscritura,
  - publicación y error si está desconectado,
  - no conexión en creación de bean (`MqttConfigTest`).
- Integración Cucumber: mockear `MqttClient`/`TaskScheduler` con `@MockitoBean`;
  simular broker disponible/no disponible y verificar `200`/`503`.

## Checklist antes de terminar

1. La app arranca con broker caído; no hay `client.connect()` en `@Bean`.
2. Backoff, reconexión y resubscripción implementados y testeados.
3. Sin bloqueos en callbacks; tareas canceladas al apagar.
4. Broker caído devuelve `503`, no `500`.
5. Sin credenciales ni detalles del SDK en el dominio/controlador.
6. Tests unitarios y de integración actualizados y en verde.
