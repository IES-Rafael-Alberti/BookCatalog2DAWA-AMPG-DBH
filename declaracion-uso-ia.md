# Declaración de uso de IA

Completar por todos los integrantes, también si no se ha usado IA. No pegar
credenciales ni datos personales de terceros.

| Integrante | Herramienta/modelo o «no utilizada» | Uso concreto | Archivos/commits afectados | Cómo se verificó y qué se aprendió |
|---|---|---|---|---|
| Dylan Bauti Huelva | ChatGPT | Consultas puntuales para interpretar errores de compilación de las semillas y repasar la diferencia entre advice global y mapeos locales | Pruebas propias (`CatalogFlowOwnTest`, `BookServiceOwnTest`), README | Se verificó cada respuesta ejecutando `./mvnw test` y leyendo el diff antes de commitear; aprendí por qué el handler local tiene prioridad sobre el `@RestControllerAdvice` y cómo `ResponseEntity.of(Optional...)` traduce un `null` a 404 de forma transitoria |
| Antonio Manuel Pérez Gómez | GitHub Copilot | Autocompletado de imports y plantillas de test MockMvc mientras se escribían a mano las clases y reglas | `BookService`, `GlobalExceptionHandler`, `BookCatalogRegressionTest` | Se revisó y comprendió cada sugerencia antes de aceptarla: la regla del año negativo, el payload uniforme y el orden de los handlers se escribieron manualmente y se validaron con la suite en verde; aprendí a distinguir un rojo de compilación de un rojo de comportamiento |

Cada integrante debe comprender y poder defender sus cambios. La IA puede
ayudar a interpretar errores y conceptos; no sustituye la autoría ni justifica
copiar una solución completa sin entenderla.
