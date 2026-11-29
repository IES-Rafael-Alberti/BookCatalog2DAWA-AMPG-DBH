package com.example.catalog.dto;

/** Representación pública de un libro: los cuatro campos de entrada más el id. */
public record BookResponseDTO(Long id, String isbn, String title, String author, int year) {
}
