package com.vendacerta.sales.model;

import com.vendacerta.product.model.Product;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "sale_items")
public class SaleItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "sale_id")
    private Sale sale;
    @ManyToOne(optional = false) @JoinColumn(name = "product_id")
    private Product product;
    @Column(nullable = false)
    private int quantity;
    @Column(name = "unit_price", nullable = false, precision = 19, scale = 2)
    private BigDecimal unitPrice;
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal subtotal;
    protected SaleItem() {}
    public SaleItem(Product product, int quantity) {
        if (product == null || !product.isActive() || quantity <= 0)
            throw new IllegalArgumentException("Produto ativo e quantidade positiva são obrigatórios.");
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = product.getPrice();
        this.subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        if (subtotal.precision() - subtotal.scale() > 17)
            throw new IllegalArgumentException("Valor do item excede o limite permitido.");
    }
    void attach(Sale sale) { this.sale = sale; }
    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public BigDecimal getSubtotal() { return subtotal; }
}
