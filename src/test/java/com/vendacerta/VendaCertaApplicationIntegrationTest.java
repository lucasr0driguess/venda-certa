package com.vendacerta;

import com.vendacerta.product.model.Product;
import com.vendacerta.product.model.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class VendaCertaApplicationIntegrationTest {

    @Autowired
    private ProductRepository productRepository;

    @Test
    void shouldLoadContextAndPersistProductInIsolatedDatabase() {
        Product saved = productRepository.saveAndFlush(
                new Product("Café", "789100000001", null, new BigDecimal("18.90"), 0)
        );

        assertThat(saved.getId()).isNotNull();
        assertThat(productRepository.findByIdAndActiveTrue(saved.getId())).contains(saved);
    }
}
