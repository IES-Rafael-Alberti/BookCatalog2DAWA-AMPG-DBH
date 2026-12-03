package com.example.catalog;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Prueba propia del grupo: recorre el CRUD real contra la aplicación arrancada
 * (sin mocks), creando su propio recurso y siguiendo el id devuelto.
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
                .andExpect(header().string("Location", org.hamcrest.Matchers.startsWith("/books/")))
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
    void unknownIdIsNotFoundOnEveryRead() throws Exception {
        mvc.perform(get("/books/999")).andExpect(status().isNotFound());
        mvc.perform(put("/books/999").contentType("application/json")
                        .content("""
                                {"isbn":"978-1","title":"DDD","author":"Evans","year":2003}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void deletingTwiceReturnsNotFoundTheSecondTime() throws Exception {
        String location = create("Clean Code");
        mvc.perform(delete(location)).andExpect(status().isNoContent());
        mvc.perform(delete(location)).andExpect(status().isNotFound());
    }

    @Test
    void negativeYearIsRejectedAsBadRequest() throws Exception {
        mvc.perform(post("/books").contentType("application/json")
                        .content("""
                                {"isbn":"978-1","title":"Old","author":"Evans","year":-1}
                                """))
                .andExpect(status().isBadRequest());
    }
}
