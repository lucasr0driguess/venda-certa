package com.vendacerta.product.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository);
    }

    @Test
    void shouldCreateProduct() {
        ProductCommand command = command("Café", "7891");
        when(productRepository.findByBarcode("7891")).thenReturn(Optional.empty());
        when(productRepository.save(org.mockito.ArgumentMatchers.any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = productService.create(command);

        assertThat(response.name()).isEqualTo("Café");
        assertThat(response.stockQuantity()).isZero();
        verify(productRepository).save(org.mockito.ArgumentMatchers.any(Product.class));
    }

    @Test
    void shouldRejectDuplicateBarcodeWithoutSaving() {
        when(productRepository.findByBarcode("7891"))
                .thenReturn(Optional.of(new Product("Outro", "7891", null, new BigDecimal("2.00"), 0)));

        assertThatThrownBy(() -> productService.create(command("Café", "7891")))
                .isInstanceOf(DuplicateBarcodeException.class);

        verify(productRepository, never()).save(org.mockito.ArgumentMatchers.any(Product.class));
    }

    @Test
    void shouldListAndSearchOnlyThroughRepositoryQueries() {
        Product coffee = new Product("Café", "7891", null, new BigDecimal("18.90"), 0);
        when(productRepository.findAllByActiveTrueOrderByNameAsc()).thenReturn(List.of(coffee));
        when(productRepository.findByNameContainingIgnoreCaseAndActiveTrueOrderByNameAsc("caf"))
                .thenReturn(List.of(coffee));

        assertThat(productService.list(null)).extracting("name").containsExactly("Café");
        assertThat(productService.list(" caf ")).extracting("name").containsExactly("Café");
    }

    @Test
    void shouldRejectMissingProduct() {
        when(productRepository.findByIdAndActiveTrue(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> productService.findById(99L))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void shouldDeactivateExistingProduct() {
        Product product = new Product("Café", "7891", null, new BigDecimal("18.90"), 0);
        when(productRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(product));

        productService.delete(1L);

        assertThat(product.isActive()).isFalse();
        verify(productRepository).save(product);
    }

    private ProductCommand command(String name, String barcode) {
        return new ProductCommand(name, barcode, null, new BigDecimal("18.90"), 0);
    }
}
