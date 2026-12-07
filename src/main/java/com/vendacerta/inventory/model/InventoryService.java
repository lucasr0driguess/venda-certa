package com.vendacerta.inventory.model;

import com.vendacerta.product.model.*;
import com.vendacerta.sales.model.Sale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import java.util.List;

@Service
public class InventoryService {
    private final ProductRepository products;
    private final StockMovementRepository movements;
    public InventoryService(ProductRepository products, StockMovementRepository movements) {
        this.products = products;
        this.movements = movements;
    }
    public record StockView(Long productId, String name, int quantity, int minimumStock, boolean lowStock) {
        public static StockView from(Product p) {
            return new StockView(p.getId(), p.getName(), p.getStockQuantity(), p.getMinimumStock(), p.isLowStock());
        }
    }
    @Transactional(readOnly = true)
    public List<StockView> list() {
        return products.findAllByActiveTrueOrderByNameAsc().stream().map(StockView::from).toList();
    }
    @Transactional
    public StockView enter(Long productId, int quantity) {
        Product product = products.findActiveForUpdate(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));
        product.addStock(quantity);
        movements.save(new StockMovement(product, StockMovement.Type.ENTRY, quantity, null));
        return StockView.from(product);
    }
    // The caller holds the product lock within the enclosing sale transaction.
    @Transactional(propagation = Propagation.MANDATORY)
    public void withdraw(Product product, int quantity, Sale sale) {
        product.removeStock(quantity);
        movements.save(new StockMovement(product, StockMovement.Type.SALE, quantity, sale));
    }
}
