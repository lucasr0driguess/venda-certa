package com.vendacerta.inventory.model;

import com.vendacerta.product.model.Product;
import com.vendacerta.sales.model.Sale;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "stock_movements")
public class StockMovement {
    public enum Type { ENTRY, SALE }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "product_id")
    private Product product;
    @ManyToOne @JoinColumn(name = "sale_id")
    private Sale sale;
    @Enumerated(EnumType.STRING) @Column(name = "movement_type", nullable = false, length = 16)
    private Type type;
    @Column(nullable = false)
    private int quantity;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected StockMovement() {}
    public StockMovement(Product product, Type type, int quantity, Sale sale) {
        if (product == null || type == null || quantity <= 0)
            throw new IllegalArgumentException("Movimentação inválida.");
        if (type == Type.SALE && sale == null)
            throw new IllegalArgumentException("A saída deve estar associada à venda.");
        this.product = product;
        this.type = type;
        this.quantity = quantity;
        this.sale = sale;
        this.createdAt = Instant.now();
    }
}
