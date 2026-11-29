package com.example.catalog.model;

/** Modelo interno de un libro del catálogo. No es una entidad JPA. */
public record Book(Long id, String isbn, String title, String author, int year) {
}
