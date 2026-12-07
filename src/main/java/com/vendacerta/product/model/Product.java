package com.vendacerta.product.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(name = "products")
public class Product {

    public static final int MAX_NAME_LENGTH = 120;
    public static final int MAX_BARCODE_LENGTH = 64;
    public static final int MAX_DESCRIPTION_LENGTH = 500;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = MAX_NAME_LENGTH)
    private String name;

    @Column(nullable = false, unique = true, length = MAX_BARCODE_LENGTH)
    private String barcode;

    @Column(length = MAX_DESCRIPTION_LENGTH)
    private String description;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal price;

    @Column(name = "stock_quantity", nullable = false)
    private int stockQuantity;

    @Column(name = "minimum_stock", nullable = false)
    private int minimumStock;

    @Column(nullable = false)
    private boolean active;

    protected Product() {
    }

    public Product(String name, String barcode, String description, BigDecimal price, int minimumStock) {
        ProductData data = validate(name, barcode, description, price, minimumStock);
        apply(data);
        this.stockQuantity = 0;
        this.active = true;
    }

    public void update(String name, String barcode, String description, BigDecimal price, int minimumStock) {
        ProductData data = validate(name, barcode, description, price, minimumStock);
        apply(data);
    }

    public void deactivate() {
        this.active = false;
    }

    public void addStock(int quantity) {
        requirePositiveQuantity(quantity);
        if (!active) throw new IllegalArgumentException("Produto inativo.");
        if (quantity > Integer.MAX_VALUE - stockQuantity) {
            throw new IllegalArgumentException("Quantidade excede o limite de estoque.");
        }
        stockQuantity += quantity;
    }

    public void removeStock(int quantity) {
        requirePositiveQuantity(quantity);
        if (!active) throw new IllegalArgumentException("Produto inativo.");
        if (quantity > stockQuantity) throw new IllegalArgumentException("Estoque insuficiente para " + name + ".");
        stockQuantity -= quantity;
    }

    public boolean isLowStock() {
        return stockQuantity <= minimumStock;
    }

    private void requirePositiveQuantity(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("A quantidade deve ser inteira e positiva.");
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getBarcode() {
        return barcode;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public int getMinimumStock() {
        return minimumStock;
    }

    public boolean isActive() {
        return active;
    }

    private static ProductData validate(
            String name,
            String barcode,
            String description,
            BigDecimal price,
            int minimumStock
    ) {
        String normalizedName = requireText(name, "O nome é obrigatório.", MAX_NAME_LENGTH);
        String normalizedBarcode = requireText(
                barcode,
                "O código de barras é obrigatório.",
                MAX_BARCODE_LENGTH
        );
        String normalizedDescription = normalizeOptional(description, MAX_DESCRIPTION_LENGTH);

        if (price == null || price.signum() <= 0) {
            throw new IllegalArgumentException("O preço deve ser maior que zero.");
        }
        if (price.scale() > 2) {
            throw new IllegalArgumentException("O preço deve possuir no máximo duas casas decimais.");
        }
        if (minimumStock < 0) {
            throw new IllegalArgumentException("O estoque mínimo não pode ser negativo.");
        }

        return new ProductData(
                normalizedName,
                normalizedBarcode,
                normalizedDescription,
                price,
                minimumStock
        );
    }

    private static String requireText(String value, String message, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        String normalized = value.trim();
        if (normalized.length() > maxLength) {
            throw new IllegalArgumentException("O valor deve possuir no máximo " + maxLength + " caracteres.");
        }
        return normalized;
    }

    private static String normalizeOptional(String value, int maxLength) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim();
        if (normalized.length() > maxLength) {
            throw new IllegalArgumentException("A descrição deve possuir no máximo " + maxLength + " caracteres.");
        }
        return normalized;
    }

    private void apply(ProductData data) {
        this.name = data.name();
        this.barcode = data.barcode();
        this.description = data.description();
        this.price = data.price();
        this.minimumStock = data.minimumStock();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Product product)) {
            return false;
        }
        return id != null && Objects.equals(id, product.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    private record ProductData(
            String name,
            String barcode,
            String description,
            BigDecimal price,
            int minimumStock
    ) {
    }
}
