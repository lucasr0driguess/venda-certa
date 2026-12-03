package com.vendacerta.product.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductTest {

    @Test
    void shouldCreateValidProductWithZeroInitialStock() {
        Product product = product();

        assertThat(product.getName()).isEqualTo("Café");
        assertThat(product.getBarcode()).isEqualTo("789100000001");
        assertThat(product.getDescription()).isEqualTo("Pacote de 500 g");
        assertThat(product.getPrice()).isEqualByComparingTo("18.90");
        assertThat(product.getStockQuantity()).isZero();
        assertThat(product.getMinimumStock()).isZero();
        assertThat(product.isActive()).isTrue();
    }

    @Test
    void shouldRejectInvalidRequiredData() {
        assertThatThrownBy(() -> new Product(" ", "789", null, new BigDecimal("1.00"), 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("O nome é obrigatório.");
        assertThatThrownBy(() -> new Product("Café", " ", null, new BigDecimal("1.00"), 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("O código de barras é obrigatório.");
        assertThatThrownBy(() -> new Product("Café", "789", null, BigDecimal.ZERO, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("O preço deve ser maior que zero.");
        assertThatThrownBy(() -> new Product("Café", "789", null, new BigDecimal("1.001"), 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("O preço deve possuir no máximo duas casas decimais.");
        assertThatThrownBy(() -> new Product("Café", "789", null, new BigDecimal("1.00"), -1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("O estoque mínimo não pode ser negativo.");
    }

    @Test
    void shouldPreservePreviousDataWhenUpdateIsInvalid() {
        Product product = product();

        assertThatThrownBy(() -> product.update("Novo nome", "999", null, BigDecimal.ZERO, 4))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(product.getName()).isEqualTo("Café");
        assertThat(product.getBarcode()).isEqualTo("789100000001");
        assertThat(product.getPrice()).isEqualByComparingTo("18.90");
        assertThat(product.getMinimumStock()).isZero();
    }

    @Test
    void shouldDeactivateProduct() {
        Product product = product();
        product.deactivate();
        assertThat(product.isActive()).isFalse();
    }

    private Product product() {
        return new Product(
                " Café ",
                " 789100000001 ",
                " Pacote de 500 g ",
                new BigDecimal("18.90"),
                0
        );
    }
}
