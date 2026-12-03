package com.vendacerta.product.controller;

import com.vendacerta.product.model.Product;

import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        String name,
        String barcode,
        String description,
        BigDecimal price,
        int stockQuantity,
        int minimumStock
) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getBarcode(),
                product.getDescription(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getMinimumStock()
        );
    }
}
