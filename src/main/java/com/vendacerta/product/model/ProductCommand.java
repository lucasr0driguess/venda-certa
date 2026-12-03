package com.vendacerta.product.model;

import java.math.BigDecimal;

public record ProductCommand(
        String name,
        String barcode,
        String description,
        BigDecimal price,
        int minimumStock
) {
}
