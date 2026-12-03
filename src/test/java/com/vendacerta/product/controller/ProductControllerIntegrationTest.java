package com.vendacerta.product.controller;

import com.vendacerta.product.model.Product;
import com.vendacerta.product.model.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void cleanDatabase() {
        productRepository.deleteAll();
    }

    @Test
    void shouldCreateAndReturnProductWithZeroStock() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest("Café", "7891")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Café"))
                .andExpect(jsonPath("$.barcode").value("7891"))
                .andExpect(jsonPath("$.stockQuantity").value(0));
    }

    @Test
    void shouldRejectInvalidProductAndExposeFieldMessages() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","barcode":"","price":0,"minimumStock":-1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Corrija os dados informados."))
                .andExpect(jsonPath("$.fields.name").exists())
                .andExpect(jsonPath("$.fields.barcode").exists())
                .andExpect(jsonPath("$.fields.price").exists())
                .andExpect(jsonPath("$.fields.minimumStock").exists());
    }

    @Test
    void shouldRejectFractionalMinimumStock() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"Café",
                                  "barcode":"7891",
                                  "price":10.00,
                                  "minimumStock":1.5
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectDuplicateBarcode() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest("Café", "7891")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest("Outro", "7891")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Já existe um produto com o código de barras 7891."));
    }

    @Test
    void shouldUpdateWithoutChangingIdentifier() throws Exception {
        Product product = save("Café", "7891");

        mockMvc.perform(put("/api/products/{id}", product.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest("Café especial", "7891")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(product.getId()))
                .andExpect(jsonPath("$.name").value("Café especial"));
    }

    @Test
    void shouldPreservePreviousDataWhenUpdateIsInvalid() throws Exception {
        Product product = save("Café", "7891");

        mockMvc.perform(put("/api/products/{id}", product.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Novo nome","barcode":"7891","price":0,"minimumStock":0}
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/products/{id}", product.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Café"))
                .andExpect(jsonPath("$.price").value(10.0));
    }

    @Test
    void shouldListSearchAndReturnEmptyResult() throws Exception {
        save("Café", "7891");
        save("Açúcar", "7892");

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
        mockMvc.perform(get("/api/products").param("search", "café"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Café"));
        mockMvc.perform(get("/api/products").param("search", "inexistente"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void shouldSoftDeleteProduct() throws Exception {
        Product product = save("Café", "7891");

        mockMvc.perform(delete("/api/products/{id}", product.getId()))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/products/{id}", product.getId()))
                .andExpect(status().isNotFound());

        Product deleted = productRepository.findById(product.getId()).orElseThrow();
        org.assertj.core.api.Assertions.assertThat(deleted.isActive()).isFalse();
    }

    @Test
    void shouldServeClientWithNavigationAndDeleteCancellation() throws Exception {
        mockMvc.perform(get("/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Produtos")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Estoque")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Vendas")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("data-section-link=\"reports\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("id=\"cancel-delete\"")));
    }

    private Product save(String name, String barcode) {
        return productRepository.saveAndFlush(
                new Product(name, barcode, null, new BigDecimal("10.00"), 0)
        );
    }

    private String validRequest(String name, String barcode) {
        return """
                {
                  "name":"%s",
                  "barcode":"%s",
                  "description":"Pacote",
                  "price":18.90,
                  "minimumStock":0
                }
                """.formatted(name, barcode);
    }
}
