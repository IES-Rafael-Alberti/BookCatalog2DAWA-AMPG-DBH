package com.example.catalog;

import com.example.catalog.dto.BookRequestDTO;
import com.example.catalog.dto.BookResponseDTO;
import com.example.catalog.service.BookService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pruebas unitarias propias del servicio real: sin Spring ni MockMvc. Una
 * verificación de delegación con `@MockitoBean` no demuestra que los libros
 * se guarden; estas pruebas sí.
 */
class BookServiceOwnTest {

    private final BookService service = new BookService();

    private BookRequestDTO request(String title, int year) {
        return new BookRequestDTO("978-1", title, "Evans", year);
    }

    @Test
    void createAssignsSequentialIds() {
        BookResponseDTO first = service.create(request("DDD", 2003));
        BookResponseDTO second = service.create(request("Blue Book", 1975));

        assertThat(first.id()).isNotNull();
        assertThat(second.id()).isNotNull();
        assertThat(second.id()).isGreaterThan(first.id());
        assertThat(first.isbn()).isEqualTo("978-1");
        assertThat(first.year()).isEqualTo(2003);
    }

    @Test
    void listReflectsEverythingCreated() {
        service.create(request("DDD", 2003));
        service.create(request("Blue Book", 1975));

        List<BookResponseDTO> books = service.list();

        assertThat(books).hasSize(2);
        assertThat(books).extracting(BookResponseDTO::title)
                .containsExactlyInAnyOrder("DDD", "Blue Book");
    }

    @Test
    void getReturnsWhatCreateStored() {
        BookResponseDTO created = service.create(request("DDD", 2003));

        BookResponseDTO stored = service.get(created.id());

        assertThat(stored.id()).isEqualTo(created.id());
        assertThat(stored.title()).isEqualTo("DDD");
        assertThat(stored.author()).isEqualTo("Evans");
    }

    @Test
    void updateKeepsIdAndReplacesFields() {
        BookResponseDTO created = service.create(request("DDD", 2003));

        BookResponseDTO updated = service.update(created.id(), request("DDD 2", 2024));

        assertThat(updated.id()).isEqualTo(created.id());
        assertThat(updated.title()).isEqualTo("DDD 2");
        assertThat(updated.year()).isEqualTo(2024);
        assertThat(service.get(created.id()).title()).isEqualTo("DDD 2");
    }

    @Test
    void deleteRemovesFromListing() {
        BookResponseDTO created = service.create(request("DDD", 2003));

        service.delete(created.id());

        assertThat(service.list()).isEmpty();
    }
}
