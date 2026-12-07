package com.vendacerta.sales.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Entity
@Table(name = "sales")
public class Sale {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal total;
    @OneToMany(mappedBy = "sale", cascade = CascadeType.ALL)
    private List<SaleItem> items = new ArrayList<>();
    protected Sale() {}
    public Sale(List<SaleItem> items) {
        if (items == null || items.isEmpty()) throw new IllegalArgumentException("A venda deve possuir ao menos um item.");
        this.occurredAt = Instant.now();
        this.total = BigDecimal.ZERO;
        for (SaleItem item : items) {
            item.attach(this);
            this.items.add(item);
            total = total.add(item.getSubtotal());
        }
    }
    public Long getId() { return id; }
    public Instant getOccurredAt() { return occurredAt; }
    public BigDecimal getTotal() { return total; }
    public List<SaleItem> getItems() { return Collections.unmodifiableList(items); }
}
