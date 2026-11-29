package com.example.catalog.dto;

/** Datos de entrada que envía el cliente para crear o modificar un libro. */
public record BookRequestDTO(String isbn, String title, String author, int year) {
}
