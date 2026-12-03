package com.example.catalog.service;

/** Recurso solicitado que no existe en el catálogo. */
public class BookNotFoundException extends RuntimeException {
    public BookNotFoundException(String message) {
        super(message);
    }
}
