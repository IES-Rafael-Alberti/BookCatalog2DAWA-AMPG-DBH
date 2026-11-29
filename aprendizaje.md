# Registro de aprendizaje del grupo

## Entrega 1

- Comportamiento que añadimos o contrato que evolucionamos: ninguno nuevo. Leímos y ejecutamos el esqueleto proporcionado: cinco endpoints de eco en `/books` (`GET` colección, `GET`/`PUT`/`DELETE` recurso y `POST`) que devuelven texto plano con `produces = text/plain`.
- Test y rojo observado: no hay rojo propio en esta etapa. El eco ya venía implementado y la semilla `BookCheckpoint01Test` está verde desde el arranque; entender el código proporcionado no equivale a haberlo desarrollado con TDD.
- Cambio mínimo y resultado verde: `./mvnw test` → 6 pruebas verdes (5 de eco + carga de contexto). Verificado también en red con `./mvnw spring-boot:run` y `curl http://localhost:8080/books`, que responde `GET /books`.
- Refactorización: ninguna; el punto de partida no se toca en esta entrega.
- Decisiones sobre capas y contrato HTTP: todo vive en `BookController`; los verbos REST distinguen colección (`/books`) de recurso (`/books/{id}`). Este contrato de texto es provisional: al pasar a JSON en la entrega 2, el eco deja de ser la salida y no se mantienen ambos contratos a la vez.
- Contribuciones, revisión y siguiente paso: arranque, lectura y verificación por dbauhue1708; abrimos la entrega 2 en grupo con activación de su semilla.

## Entrega N

- Comportamiento que añadimos o contrato que evolucionamos:
- Test y rojo observado (distinguir compilación/configuración de comportamiento):
- Cambio mínimo y resultado verde:
- Refactorización:
- Decisiones sobre capas y contrato HTTP:
- Contribuciones, revisión y siguiente paso:
