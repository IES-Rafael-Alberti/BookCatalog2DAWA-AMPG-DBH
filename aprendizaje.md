# Registro de aprendizaje del grupo

## Entrega 1

- Comportamiento que añadimos o contrato que evolucionamos: ninguno nuevo. Leímos y ejecutamos el esqueleto proporcionado: cinco endpoints de eco en `/books` (`GET` colección, `GET`/`PUT`/`DELETE` recurso y `POST`) que devuelven texto plano con `produces = text/plain`.
- Test y rojo observado: no hay rojo propio en esta etapa. El eco ya venía implementado y la semilla `BookCheckpoint01Test` está verde desde el arranque; entender el código proporcionado no equivale a haberlo desarrollado con TDD.
- Cambio mínimo y resultado verde: `./mvnw test` → 6 pruebas verdes (5 de eco + carga de contexto). Verificado también en red con `./mvnw spring-boot:run` y `curl http://localhost:8080/books`, que responde `GET /books`.
- Refactorización: ninguna; el punto de partida no se toca en esta entrega.
- Decisiones sobre capas y contrato HTTP: todo vive en `BookController`; los verbos REST distinguen colección (`/books`) de recurso (`/books/{id}`). Este contrato de texto es provisional: al pasar a JSON en la entrega 2, el eco deja de ser la salida y no se mantienen ambos contratos a la vez.
- Contribuciones, revisión y siguiente paso: arranque, lectura y verificación por dbauhue1708; abrimos la entrega 2 en grupo con activación de su semilla.

## Entrega 2

- Comportamiento que añadimos o contrato que evolucionamos: el contrato pasa de eco en texto plano a JSON. Creamos el modelo interno `Book` (record, sin JPA), los DTOs `BookRequestDTO`/`BookResponseDTO` y un CRUD completo en memoria: alta, consulta, modificación y borrado sobre `/books`, con ids numéricos generados por la aplicación.
- Test y rojo observado: al activar la semilla 2 con `java classroom/ActivarEntrega.java 2`, los tres casos fallan porque el controlador seguía devolviendo texto (`POST /books` con `text/plain`); el JSON esperado no existía. Es un rojo de comportamiento, no de compilación.
- Cambio mínimo y resultado verde: retiramos `produces = MediaType.TEXT_PLAIN_VALUE`, leemos el cuerpo con `@RequestBody BookRequestDTO` y devolvemos DTOs; la colección pasa a un `ConcurrentHashMap` con `AtomicLong` para los ids. `./mvnw test` → 4 pruebas verdes (3 de la semilla + contexto).
- Refactorización: extracción del mapeo `toResponse(Book)` para no repetir la construcción del DTO en cada operación.
- Decisiones sobre capas y contrato HTTP: en esta etapa todo sigue en el controlador, como pide el slice; el POST aún responde `200` (el `201` llega en la entrega 3). El GET de un id inexistente ya responde `404` porque lo consideramos parte natural del contrato de lectura. Al pasar a JSON retiramos el eco: no mantenemos tests de texto como si siguiera vigente.
- Contribuciones, revisión y siguiente paso: implementación y activación por apergom; dbauhue1708 revisó el diff y añadirá en el siguiente commit pruebas propias del flujo completo.

## Entrega 3

- Comportamiento que añadimos o contrato que evolucionamos: semántica HTTP precisa con `ResponseEntity`. La creación pasa de `200` a `201 Created` con cabecera `Location: /books/{id}` y el borrado pasa a `204 No Content` sin cuerpo. GET y PUT conservan `200` con representación.
- Test y rojo observado: al activar la semilla 3, los tres casos fallan porque el POST seguía respondiendo `200` sin `Location` y el DELETE respondía `200`. Rojo de comportamiento con el proyecto compilando.
- Cambio mínimo y resultado verde: `ResponseEntity.created(URI.create(...))` en `create` y `ResponseEntity.noContent().build()` en `delete`. Adaptamos también nuestra prueba `CatalogFlowOwnTest` al contrato nuevo, porque no se mantienen a la vez la expectativa de `200` y la de `201`: el historial de Git conserva la etapa anterior. `./mvnw test` → suite verde.
- Refactorización: ninguna funcional; solo el ajuste de expectativas propias al contrato vigente.
- Decisiones sobre capas y contrato HTTP: el controlador decide el código y la `Location`, que apunta a la URL real del recurso creado, nunca a una URL inventada. `204` no lleva cuerpo: el borrado es correcto y no hay nada que representar.
- Contribuciones, revisión y siguiente paso: cambio HTTP y adaptación de semilla por apergom; dbauhue1708 revisará que la `Location` sea utilizable de verdad en la prueba propia (siguiéndola en GET/PUT/DELETE en lugar de reconstruir la ruta).

## Entrega 4

- Comportamiento que añadimos o contrato que evolucionamos: el contrato HTTP no cambia; cambia la estructura. Extraemos `com.example.catalog.service.BookService` y el controlador pasa a delegar por constructor: Controller → Service → almacenamiento. La colección, la generación de ids y el mapeo a DTO dejan de estar en el controlador.
- Test y rojo observado: al activar la semilla 4, el proyecto no compila porque no existe el paquete `service`; es una carencia de estructura, no el rojo de un comportamiento. Creamos la firma mínima para compilar y después la semilla MVC (que simula el servicio con `@MockitoBean`) pasó al verde con la delegación.
- Cambio mínimo y resultado verde: servicio con la firma del contrato (`list`, `get`, `create`, `update`, `delete`) anotado `@Service`, inyectado por constructor. `./mvnw test` → 8 pruebas verdes (5 de delegación MVC, nuestra regresión de flujo real y contexto).
- Refactorización: el mapeo `Book → BookResponseDTO` baja al servicio; el controlador solo traduce HTTP (rutas, cuerpo, códigos y `Location`) y ya no toca el modelo `Book`.
- Decisiones sobre capas y contrato HTTP: el servicio no importa `ResponseEntity` ni ningún tipo de HTTP. Para el id inexistente usamos transitoriamente `ResponseEntity.of(Optional.ofNullable(...))`: el servicio devuelve `null` y el borde web decide `404`; lo sustituiremos por una excepción específica en la entrega 5, que es la evolución que enseña el material de clase. Una verificación de delegación con mock no prueba que se guarden libros: por eso mantenemos la regresión real y añadiremos pruebas unitarias propias del servicio.
- Contribuciones, revisión y siguiente paso: extracción del servicio por apergom; dbauhue1708 revisa el corte de responsabilidades y añade a continuación las pruebas unitarias propias del servicio real.

## Entrega 5

- Comportamiento que añadimos o contrato que evolucionamos: definimos excepciones propias de aplicación y las lanzamos desde el servicio: `BookNotFoundException` para un recurso inexistente y `InvalidBookException` para una entrada o regla rechazada. El controlador las traduce con mapeos locales a `404` y `400`.
- Test y rojo observado: al activar la semilla 5, primero hubo rojo de compilación (no existían las clases de excepción). Tras crearlas, los tres casos de la semilla MVC pasaron con los handlers locales. Como regla nueva de negocio añadimos en el servicio la validación `Year must not be negative`, probada por nuestras pruebas unitarias.
- Cambio mínimo y resultado verde: `get`/`update`/`delete` de un id inexistente lanzan `BookNotFoundException("Book not found: " + id)`; `create`/`update` validan el año. El controlador pierde el `ResponseEntity.of(Optional.ofNullable(...))` transitorio de la entrega 4 y gana dos `@ExceptionHandler` locales. `./mvnw test` → 11 pruebas verdes.
- Refactorización: la comprobación de negocio común a `create` y `update` quedó extraída en un `validate(BookRequestDTO)` privado del servicio.
- Decisiones sobre capas y contrato HTTP: el servicio no devuelve `null` como sustituto de una excepción y no usa `404` para todo: recurso inexistente (`404`) y regla incumplida (`400`) son problemas distintos, como enseña la sesión de referencia. Los mapeos son todavía locales: la entrega 6 los sube a un advice global con un cuerpo uniforme.
- Contribuciones, revisión y siguiente paso: excepciones, reglas y mapeo local por apergom; dbauhue1708 revisará y añadirá pruebas propias de `404`/`400` sobre el flujo real y el servicio.

## Entrega 6

- Comportamiento que añadimos o contrato que evolucionamos: centralizamos el manejo de errores en `com.example.catalog.web.GlobalExceptionHandler` (`@RestControllerAdvice`) con el cuerpo uniforme `ErrorPayload(error, message, timestamp)`. Retiramos los mapeos locales del controlador para que no tengan prioridad sobre el advice. Activamos `@Valid` con `@NotBlank` en isbn/title/author y `@Min(0)` en year.
- Test y rojo observado: al activar la semilla 6 hubo rojo de compilación (no existían `ErrorPayload` ni `GlobalExceptionHandler`). Después, los casos de payload pasaron solo tras retirar los handlers locales: el handler local tiene prioridad sobre el advice y devolvía cuerpos vacíos.
- Cambio mínimo y resultado verde: advice con `NOT_FOUND` (404), `BAD_REQUEST` (400), `VALIDATION_ERROR` (400 con el primer mensaje de Bean Validation), `BAD_REQUEST` para JSON ilegible o tipo incorrecto (400), errores de protocolo 405/415/406 conservando su código, y fallback `INTERNAL_ERROR` (500) que oculta los detalles internos con el mensaje público «Unexpected error». `./mvnw test` → 18 pruebas verdes.
- Refactorización: el controlador pierde los dos `@ExceptionHandler` y queda solo HTTP y delegación; ninguna clase del servicio sigue importando tipos de HTTP.
- Decisiones sobre capas y contrato HTTP: los datos inválidos y las solicitudes ilegibles no son un `500`, y un fallo inesperado no expone detalles internos. En errores esperables el `message` explica el fallo; en el inesperado es genérico. El timestamp se genera en ejecución con `Instant.now()`. Spring elige el handler más específico, no el primero escrito: el fallback queda el último por legibilidad.
- Contribuciones, revisión y siguiente paso: advice, payload y validación por apergom, trasladando lo visto en la sesión 5 del material de referencia; dbauhue1708 revisará y endurecerá las pruebas propias con el cuerpo uniforme.

## Cierre de la práctica

- Estado final: entrega 6 activa (`classroom/entrega-activa.txt` = 6) y suite
  completa en verde: 22 pruebas (semilla de la entrega 6, pruebas propias del
  flujo, unitarias del servicio y regresión end-to-end).
- CI: `./mvnw --batch-mode verify` ejecuta la entrega activa y las pruebas
  propias del grupo en cada push.
- El historial conserva las seis etapas con commits `Entrega X: ...` y la
  evolución deliberada de contratos incompatibles (eco → JSON, `200` → `201`,
  errores vacíos → payload uniforme).
- Próximo tramo (fuera de esta práctica): persistencia real, migraciones y
  autenticación en Gestión de eventos.

