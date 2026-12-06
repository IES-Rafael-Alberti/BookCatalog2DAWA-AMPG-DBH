package com.example.catalog;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Prueba propia del grupo: recorre el CRUD real contra la aplicación arrancada
 * (sin mocks), creando su propio recurso y siguiendo la Location devuelta.
 */
@SpringBootTest
@AutoConfigureMockMvc
class CatalogFlowOwnTest {

    @Autowired MockMvc mvc;

    private String create(String title) throws Exception {
        return mvc.perform(post("/books").contentType("application/json")
                        .content("""
                                {"isbn":"978-84","title":"%s","author":"Martin","year":2008}
                                """.formatted(title)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", startsWith("/books/")))
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value(title))
                .andReturn().getResponse().getHeader("Location");
    }

    @Test
    void locationIsUsableWithoutRebuildingPaths() throws Exception {
        String location = create("Clean Code");

        mvc.perform(get(location)).andExpect(status().isOk())
                .andExpect(jsonPath("$.isbn").value("978-84"))
                .andExpect(jsonPath("$.author").value("Martin"))
                .andExpect(jsonPath("$.year").value(2008));

        mvc.perform(get("/books")).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mvc.perform(put(location).contentType("application/json")
                        .content("""
                                {"isbn":"978-84","title":"Clean Coder","author":"Martin","year":2011}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Clean Coder"))
                .andExpect(jsonPath("$.year").value(2011));

        mvc.perform(get(location)).andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Clean Coder"));

        mvc.perform(delete(location)).andExpect(status().isNoContent())
                .andExpect(content().string(""));
        mvc.perform(get(location)).andExpect(status().isNotFound());
        mvc.perform(get("/books")).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void unknownIdIsNotFoundWithPayload() throws Exception {
        mvc.perform(get("/books/999")).andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Book not found: 999"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    void deletingTwiceReturnsNotFoundWithPayload() throws Exception {
        String location = create("Clean Code");
        mvc.perform(delete(location)).andExpect(status().isNoContent());
        mvc.perform(delete(location)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    void invalidYearFailsValidationBeforeReachingTheService() throws Exception {
        mvc.perform(post("/books").contentType("application/json")
                        .content("""
                                {"isbn":"978-1","title":"Old","author":"Evans","year":-1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    void malformedInputsAreBadRequestWithPayload() throws Exception {
        mvc.perform(post("/books").contentType("application/json").content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").value("Malformed request input"));
        mvc.perform(get("/books/not-a-number"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"));
    }
}
