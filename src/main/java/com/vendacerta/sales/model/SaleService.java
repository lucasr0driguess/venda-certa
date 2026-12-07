package com.vendacerta.sales.model;

import com.vendacerta.product.model.*;
import com.vendacerta.inventory.model.InventoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Sort;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Service
public class SaleService {
    private final ProductRepository products;
    private final SaleRepository sales;
    private final InventoryService inventory;
    public SaleService(ProductRepository products, SaleRepository sales, InventoryService inventory) {
        this.products = products;
        this.sales = sales;
        this.inventory = inventory;
    }
    public record ItemCommand(Long productId, int quantity) {}
    public record ItemView(Long productId, String name, int quantity, BigDecimal unitPrice, BigDecimal subtotal) {}
    public record SaleView(Long id, Instant date, List<ItemView> items, BigDecimal total) {}
    @Transactional
    public SaleView create(List<ItemCommand> commands) {
        if (commands == null || commands.isEmpty()) throw new IllegalArgumentException("A venda deve possuir ao menos um item.");
        Map<Long, Integer> quantities = new TreeMap<>();
        for (ItemCommand command : commands) {
            if (command == null || command.productId() == null || command.quantity() <= 0)
                throw new IllegalArgumentException("Item inválido.");
            try {
                quantities.merge(command.productId(), command.quantity(), Math::addExact);
            } catch (ArithmeticException e) { throw new IllegalArgumentException("Quantidade excede o limite permitido."); }
        }
        List<SaleItem> items = new ArrayList<>();
        for (var entry : quantities.entrySet()) {
            Product product = products.findActiveForUpdate(entry.getKey())
                    .orElseThrow(() -> new ProductNotFoundException(entry.getKey()));
            if (product.getStockQuantity() < entry.getValue())
                throw new IllegalArgumentException("Estoque insuficiente para " + product.getName() + ".");
            items.add(new SaleItem(product, entry.getValue()));
        }
        Sale sale = new Sale(items);
        if (sale.getTotal().precision() - sale.getTotal().scale() > 17)
            throw new IllegalArgumentException("Valor total excede o limite permitido.");
        sales.save(sale);
        for (SaleItem item : items) inventory.withdraw(item.getProduct(), item.getQuantity(), sale);
        return view(sale);
    }
    @Transactional(readOnly = true)
    public List<SaleView> list() {
        return sales.findAll(Sort.by(Sort.Direction.DESC, "occurredAt", "id")).stream().map(this::view).toList();
    }
    @Transactional(readOnly = true)
    public SaleView detail(Long id) {
        return view(sales.findById(id).orElseThrow(() -> new SaleNotFoundException(id)));
    }
    private SaleView view(Sale sale) {
        return new SaleView(sale.getId(), sale.getOccurredAt(),
                sale.getItems().stream().map(i -> new ItemView(i.getProduct().getId(),
                        i.getProduct().getName(), i.getQuantity(), i.getUnitPrice(), i.getSubtotal())).toList(),
                sale.getTotal());
    }
}
