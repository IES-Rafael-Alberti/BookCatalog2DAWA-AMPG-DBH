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
 * Regresión real del CRUD completo: un único escenario que une web, servicio y
 * almacenamiento en memoria, sin mocks. Complementa los slices MVC de las
 * semillas, que solo prueban la delegación con servicio simulado.
 */
@SpringBootTest
@AutoConfigureMockMvc
class BookCatalogRegressionTest {

    @Autowired MockMvc mvc;

    @Test
    void wholeCatalogLifecycleInOneScenario() throws Exception {
        String location = mvc.perform(post("/books").contentType("application/json")
                        .content("""
                                {"isbn":"978-1","title":"Refactoring","author":"Fowler","year":1999}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", startsWith("/books/")))
                .andExpect(jsonPath("$.id").exists())
                .andReturn().getResponse().getHeader("Location");

        mvc.perform(get(location)).andExpect(status().isOk())
                .andExpect(jsonPath("$.isbn").value("978-1"))
                .andExpect(jsonPath("$.title").value("Refactoring"))
                .andExpect(jsonPath("$.year").value(1999));

        mvc.perform(put(location).contentType("application/json")
                        .content("""
                                {"isbn":"978-1","title":"Refactoring 2","author":"Fowler","year":2018}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Refactoring 2"))
                .andExpect(jsonPath("$.year").value(2018));

        mvc.perform(get("/books")).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mvc.perform(delete(location))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        mvc.perform(get(location)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    void validationRejectsBlankTitleBeforeTheService() throws Exception {
        mvc.perform(post("/books").contentType("application/json")
                        .content("""
                                {"isbn":"978-1","title":"  ","author":"Fowler","year":1999}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void protocolErrorsKeepTheirOwnStatus() throws Exception {
        mvc.perform(put("/books"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.error").value("METHOD_NOT_ALLOWED"));
        mvc.perform(post("/books").contentType("text/plain").content("not JSON"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.error").value("UNSUPPORTED_MEDIA_TYPE"));
    }
}
