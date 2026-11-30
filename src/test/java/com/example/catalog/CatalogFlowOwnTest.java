package com.example.catalog;

import com.jayway.jsonpath.JsonPath;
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

    private long create(String title) throws Exception {
        String json = mvc.perform(post("/books").contentType("application/json")
                        .content("""
                                {"isbn":"978-84","title":"%s","author":"Martin","year":2008}
                                """.formatted(title)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value(title))
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }

    @Test
    void fullCrudFlowInMemory() throws Exception {
        long id = create("Clean Code");

        mvc.perform(get("/books/" + id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.isbn").value("978-84"))
                .andExpect(jsonPath("$.author").value("Martin"))
                .andExpect(jsonPath("$.year").value(2008));

        mvc.perform(get("/books")).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mvc.perform(put("/books/" + id).contentType("application/json")
                        .content("""
                                {"isbn":"978-84","title":"Clean Coder","author":"Martin","year":2011}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value((int) id))
                .andExpect(jsonPath("$.title").value("Clean Coder"))
                .andExpect(jsonPath("$.year").value(2011));

        mvc.perform(get("/books/" + id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Clean Coder"));

        mvc.perform(delete("/books/" + id)).andExpect(status().isNoContent())
                .andExpect(content().string(""));
        mvc.perform(get("/books/" + id)).andExpect(status().isNotFound());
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
}
