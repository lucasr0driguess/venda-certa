package com.vendacerta.product.model;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false"
})
class ProductRepositoryIntegrationTest {

    @Autowired
    private ProductRepository productRepository;

    @Test
    void shouldListAndSearchOnlyActiveProducts() {
        Product coffee = save("Café", "7891");
        save("Açúcar", "7892");
        Product inactive = save("Café descafeinado", "7893");
        inactive.deactivate();
        productRepository.saveAndFlush(inactive);

        assertThat(productRepository.findAllByActiveTrueOrderByNameAsc())
                .extracting(Product::getName)
                .containsExactly("Açúcar", "Café");
        assertThat(productRepository.findByNameContainingIgnoreCaseAndActiveTrueOrderByNameAsc("CAFÉ"))
                .containsExactly(coffee);
    }

    @Test
    void shouldFindProductByBarcode() {
        Product product = save("Café", "7891");
        assertThat(productRepository.findByBarcode("7891")).contains(product);
    }

    private Product save(String name, String barcode) {
        return productRepository.saveAndFlush(
                new Product(name, barcode, null, new BigDecimal("10.00"), 0)
        );
    }
}
