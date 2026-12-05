# Book Catalog API — práctica de grupo

**DWES · 2.º DAW · 2026/2027 · Spring Boot 4.1.1 · Java 25 · Maven Wrapper 3.9.11.**

API REST de un catálogo de libros construida de forma incremental en seis
entregas con TDD: desde el eco de texto inicial hasta un CRUD JSON completo
con capa de servicios, excepciones propias y un `@RestControllerAdvice`
global con errores uniformes. Almacenamiento **en memoria** (sin JPA ni H2,
según el enunciado).

La orientación pedagógica original del starter está en
`orientacion-hasta-sesion-5.md` y `classroom/entregas.md`; este README
documenta el resultado del grupo.

## Arranque

```bash
./mvnw spring-boot:run     # puerto 8080
./mvnw test               # suite completa (semilla activa + pruebas propias)
```

## Estructura de capas

```text
Petición HTTP → BookController → BookService → almacenamiento en memoria
                                     ↓
                          BookResponseDTO / ErrorPayload hacia HTTP
```

- **`web.BookController`**: traduce HTTP (rutas, cuerpo, códigos, `Location`)
  y delega. No contiene reglas de negocio.
- **`service.BookService`**: casos de uso y reglas (ids secuenciales,
  año no negativo). Lanza excepciones propias y no conoce tipos HTTP.
- **`model.Book`** (record) + **`dto.BookRequestDTO`/`BookResponseDTO`**:
  modelo interno y contrato público.
- **`web.GlobalExceptionHandler`** (`@RestControllerAdvice`): mapeo central
  de excepciones a códigos HTTP y al cuerpo `ErrorPayload`.

## Contrato HTTP y ejemplos

Ruta del catálogo: **`/books`**. Entrada JSON:

```json
{"isbn":"978-1","title":"DDD","author":"Evans","year":2003}
```

La respuesta añade el `id` numérico generado por la aplicación.

### Alta — `POST /books` → `201 Created` + `Location`

```bash
curl -i -X POST http://localhost:8080/books \
  -H "Content-Type: application/json" \
  -d '{"isbn":"978-1","title":"DDD","author":"Evans","year":2003}'
# HTTP/1.1 201
# Location: /books/1
# {"id":1,"isbn":"978-1","title":"DDD","author":"Evans","year":2003}
```

`201` significa que se creó un recurso nuevo; `Location` señala su URL real
y es utilizable directamente (nuestras pruebas la siguen en GET/PUT/DELETE
sin reconstruir la ruta).

### Consulta — `GET /books/{id}` → `200 OK`

```bash
curl -i http://localhost:8080/books/1
# HTTP/1.1 200 — DTO JSON del libro
```

### Listado — `GET /books` → `200 OK`, array JSON

```bash
curl -i http://localhost:8080/books
# [{"id":1,"isbn":"978-1","title":"DDD","author":"Evans","year":2003}]
```

### Modificación — `PUT /books/{id}` → `200 OK` con representación

```bash
curl -i -X PUT http://localhost:8080/books/1 \
  -H "Content-Type: application/json" \
  -d '{"isbn":"978-1","title":"DDD 2","author":"Evans","year":2024}'
# HTTP/1.1 200 — DTO actualizado, mismo id
```

### Borrado — `DELETE /books/{id}` → `204 No Content` sin cuerpo

```bash
curl -i -X DELETE http://localhost:8080/books/1
# HTTP/1.1 204 — sin cuerpo
```

## Errores JSON uniformes

Todas las respuestas de error comparten cuerpo:

```json
{"error":"NOT_FOUND","message":"Book not found: 999","timestamp":"2026-12-05T17:00:00Z"}
```

El `timestamp` se genera en cada respuesta. En el error inesperado el
`message` público es «Unexpected error», sin detalles internos.

| Causa | Código | `error` |
|---|---:|---|
| `BookNotFoundException` (recurso inexistente) | 404 | `NOT_FOUND` |
| `InvalidBookException` (regla rechazada) | 400 | `BAD_REQUEST` |
| Fallo de `@Valid` (`@NotBlank` isbn/title/author, `@Min(0)` year) | 400 | `VALIDATION_ERROR` |
| JSON ilegible o tipo de parámetro incorrecto | 400 | `BAD_REQUEST` |
| Método no soportado | 405 | `METHOD_NOT_ALLOWED` |
| Content-Type no soportado | 415 | `UNSUPPORTED_MEDIA_TYPE` |
| Accept no negociable | 406 | sin cuerpo |
| Fallo inesperado | 500 | `INTERNAL_ERROR` |

**Decisión:** no traducimos todo a 404. Un libro inexistente no es lo mismo
que un dato inválido: el recurso ausente va a `404`, la regla incumplida y la
entrada mal formada a `400`, y los datos inválidos se rechazan con
`VALIDATION_ERROR` antes de llegar al servicio.

## Decisiones sobre DTOs y capas

- El controlador nunca expone el modelo interno `Book`: emite y recibe DTOs
  (`BookRequestDTO` de entrada, `BookResponseDTO` de salida con el `id`).
- La validación de Bean Validation vive en el DTO de entrada y se activa con
  `@Valid` en el borde web; las reglas de negocio (año no negativo) viven en
  el servicio y se comunican con `InvalidBookException`. El año negativo se
  rechaza por `VALIDATION_ERROR` vía HTTP y por `InvalidBookException` si se
  llama al servicio directamente.
- Los handlers locales del controlador se retiraron al crear el advice: el
  handler local tiene prioridad y devolvía cuerpos vacíos.

## Pruebas

La entrega activa se cambia con `java classroom/ActivarEntrega.java N`
(1–6). Además de las semillas, el grupo mantiene pruebas propias:

- `CatalogFlowOwnTest` — flujo CRUD real siguiendo la `Location`, 404 con
  payload, validación y entradas mal formadas.
- `BookServiceOwnTest` — unitarias del servicio real (sin Spring): ids
  secuenciales, listado, actualización, borrado y excepciones propias.
- `BookCatalogRegressionTest` — regresión end-to-end del ciclo de vida
  completo y errores de protocolo 405/415.

## Contribuciones

El reparto de slices, revisiones cruzadas y la declaración de uso de IA
están en `equipo.md`, `aprendizaje.md` y `declaracion-uso-ia.md`.
