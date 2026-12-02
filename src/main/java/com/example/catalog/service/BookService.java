package com.example.catalog.service;

import com.example.catalog.dto.BookRequestDTO;
import com.example.catalog.dto.BookResponseDTO;
import com.example.catalog.model.Book;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Casos de uso del catálogo: coordina el almacenamiento en memoria y las reglas
 * de negocio. No conoce tipos de HTTP.
 */
@Service
public class BookService {

    private final Map<Long, Book> books = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public List<BookResponseDTO> list() {
        return books.values().stream().map(this::toResponse).toList();
    }

    public BookResponseDTO get(Long id) {
        Book book = books.get(id);
        return book == null ? null : toResponse(book);
    }

    public BookResponseDTO create(BookRequestDTO request) {
        long id = sequence.incrementAndGet();
        Book book = new Book(id, request.isbn(), request.title(), request.author(), request.year());
        books.put(id, book);
        return toResponse(book);
    }

    public BookResponseDTO update(Long id, BookRequestDTO request) {
        if (!books.containsKey(id)) return null;
        Book updated = new Book(id, request.isbn(), request.title(), request.author(), request.year());
        books.put(id, updated);
        return toResponse(updated);
    }

    public void delete(Long id) {
        books.remove(id);
    }

    private BookResponseDTO toResponse(Book book) {
        return new BookResponseDTO(book.id(), book.isbn(), book.title(), book.author(), book.year());
    }
}
