package com.example.catalog.dto;

import java.time.Instant;

/**
 * Cuerpo uniforme de los errores de la API. El timestamp se genera en cada
 * respuesta; el constructor de dos argumentos delega en el canónico.
 */
public record ErrorPayload(String error, String message, String timestamp) {

    public ErrorPayload(String error, String message) {
        this(error, message, Instant.now().toString());
    }
}
