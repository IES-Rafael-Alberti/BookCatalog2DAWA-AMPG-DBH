package com.example.catalog.service;

/** Entrada o regla de negocio rechazada por el servicio. */
public class InvalidBookException extends RuntimeException {
    public InvalidBookException(String message) {
        super(message);
    }
}
