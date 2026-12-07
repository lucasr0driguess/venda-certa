package com.vendacerta.shared.controller;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record QuantityRequest(
    @NotNull @Positive Long productId,
    @NotNull @DecimalMin("1") @DecimalMax("2147483647")
    @Digits(integer = 10, fraction = 0) BigDecimal quantity
) {
    public int integerQuantity() { return quantity.intValueExact(); }
}
