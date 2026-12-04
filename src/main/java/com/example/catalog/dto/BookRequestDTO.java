package com.example.catalog.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/** Datos de entrada que envía el cliente para crear o modificar un libro. */
public record BookRequestDTO(
        @NotBlank String isbn,
        @NotBlank String title,
        @NotBlank String author,
        @Min(0) int year) {
}
