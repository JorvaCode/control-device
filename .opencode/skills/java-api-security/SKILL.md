---
name: java-api-security
description: Implementa y revisa endpoints REST, DTOs, validación, códigos HTTP, OpenAPI y seguridad JWT en control-device. Actívala al crear o modificar controladores, DTOs, manejo de errores, configuración de seguridad, filtros o autenticación.
---

# Java API & Security (REST, DTOs y JWT)

## Cuándo usarla

- Crear o modificar `controller/`, `dto/`, `exception/`, `security/` o
  `config/SecurityConfig.java`.
- Añadir endpoints, validaciones, códigos de error o auth JWT.
- Actualizar la documentación OpenAPI/Swagger.

## Controladores

- Controladores delgados: reciben request, validan, delegan en el servicio y
  construyen la respuesta. Sin lógica de negocio ni acceso a repositorios.
- Inyección por constructor (`@RequiredArgsConstructor` o constructor explícito).
- Preferir DTOs de request/response; nunca devolver entidades JPA directamente.
- Usar `ResponseEntity<T>` con estados explícitos (`HttpStatus.OK`,
  `CREATED`, `NO_CONTENT`, `BAD_REQUEST`, etc.).
- No capturar excepciones para devolver mensajes genéricos si existe un
  `@RestControllerAdvice` centralizado; si un caso concreto necesita un status
  específico (p. ej. `503` de MQTT), mapearlo de forma explícita y testeada.
- Evitar duplicar construcción de `ErrorResponse`; usar `GlobalExceptionHandler`
  o helpers existentes.

## DTOs y validación

- DTOs en `com.control.dto/`; usar `record` cuando sea inmutable y añadir
  Bean Validation (`@NotBlank`, `@Email`, `@Size`, `@NotNull`, etc.).
- Mensajes de validación claros; no exponer detalles internos (stack traces,
  credenciales, SQL).
- No usar `any`/Object sin tipo; tipar request/response explícitamente.
- No mezclar DTO con entidad (`@Entity`).

## Contratos HTTP y errores

- Definir método, ruta, auth requerida, request, response y errores por spec.
- Códigos coherentes con el proyecto:
  - `200` lectura/operación OK
  - `201` recurso creado
  - `204` sin contenido
  - `400` validación/entrada inválida
  - `401` no autenticado/token inválido
  - `403` autenticado sin permisos
  - `404` recurso no encontrado
  - `409` conflicto si aplica
  - `503` dependencia externa no disponible (p. ej. broker MQTT caído)
  - `500` error interno
- Errores devueltos con `ErrorResponse` y mensajes consistentes.
- Validar parámetros obligatorios (`@RequestParam`, `@PathVariable`) y manejar
  errores de conversión/validación de forma centralizada.

## Seguridad y JWT

- `SecurityConfig` usa `SecurityFilterChain` con sesiones `STATELESS`, CSRF
  deshabilitado, CORS configurado y `JwtAuthenticationFilter` antes de
  `UsernamePasswordAuthenticationFilter`.
- Mantener `JwtAuthenticationEntryPoint` para respuestas `401` JSON.
- Endpoints públicos explícitos y mínimos; todo lo demás `.authenticated()`.
  Los endpoints actuales públicos permitidos son auth, OpenAPI, H2 console y
  Actuator configurado; no ampliar permisos sin justificación en spec.
- Contraseñas con `PasswordEncoder` (BCrypt), nunca comparar texto plano.
- JWT: secretos y expiración por properties/entorno; validar firma, expiración y
  usuario. No loggear tokens ni contraseñas.
- Filtros personalizados deben capturar errores de token de forma controlada y
  continuar la cadena sin romper el contexto.
- En tests de seguridad usar `MockMvc`/`@WebMvcTest` o Cucumber con `401`/`200`
  esperados según corresponda.

## OpenAPI

- Mantener `OpenApiConfig` y anotaciones/descripciones actualizadas si se añade
  un endpoint relevante.
- Los endpoints protegidos deben reflejar el esquema de seguridad Bearer cuando
  aplique.

## Checklist antes de terminar

1. Controlador delgado, DTOs validados y `ResponseEntity` explícito.
2. Sin entidades JPA en respuestas HTTP.
3. Errores mapeados correctamente (`400/401/403/404/409/503/500`).
4. Seguridad JWT respetada; no se relajan endpoints sin justificación.
5. Sin secretos/tokens/contraseñas en código, logs ni respuestas.
6. Tests unitarios del controlador/servicio y escenario de integración si aplica.
