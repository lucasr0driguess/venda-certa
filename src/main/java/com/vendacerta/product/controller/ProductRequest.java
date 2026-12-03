package com.vendacerta.product.controller;

import com.vendacerta.product.model.ProductCommand;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductRequest(
        @NotBlank(message = "O nome é obrigatório.")
        @Size(max = 120, message = "O nome deve possuir no máximo 120 caracteres.")
        String name,

        @NotBlank(message = "O código de barras é obrigatório.")
        @Size(max = 64, message = "O código de barras deve possuir no máximo 64 caracteres.")
        String barcode,

        @Size(max = 500, message = "A descrição deve possuir no máximo 500 caracteres.")
        String description,

        @NotNull(message = "O preço é obrigatório.")
        @DecimalMin(value = "0.01", message = "O preço deve ser maior que zero.")
        @Digits(integer = 17, fraction = 2, message = "O preço deve possuir no máximo duas casas decimais.")
        BigDecimal price,

        @NotNull(message = "O estoque mínimo é obrigatório.")
        @DecimalMin(value = "0", message = "O estoque mínimo não pode ser negativo.")
        @DecimalMax(value = "2147483647", message = "O estoque mínimo excede o limite permitido.")
        @Digits(integer = 10, fraction = 0, message = "O estoque mínimo deve ser um número inteiro.")
        BigDecimal minimumStock
) {
    public ProductCommand toCommand() {
        return new ProductCommand(name, barcode, description, price, minimumStock.intValueExact());
    }
}
