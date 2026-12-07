package com.vendacerta.operations;

import com.vendacerta.product.model.Product;
import com.vendacerta.sales.model.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import static org.assertj.core.api.Assertions.*;

class OperationsTest {
    Product product(String name, String price) { return new Product(name, name, null, new BigDecimal(price), 5); }
    @Test void stockBoundaries() {
        Product p = product("Café", "10.00");
        assertThat(p.isLowStock()).isTrue();
        p.addStock(3); assertThat(p.isLowStock()).isTrue();
        p.addStock(2); assertThat(p.isLowStock()).isTrue();
        p.addStock(5); assertThat(p.isLowStock()).isFalse();
        p.removeStock(10); assertThat(p.getStockQuantity()).isZero();
        for (int n : new int[]{0,-1}) {
            assertThatThrownBy(() -> p.addStock(n)).isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> p.removeStock(n)).isInstanceOf(IllegalArgumentException.class);
        }
        assertThatThrownBy(() -> p.removeStock(1)).hasMessageContaining("Estoque insuficiente");
    }
    @Test void saleCalculatesAndSnapshotsPrices() {
        Product a = product("A", "10.00"), b = product("B", "5.00");
        Sale sale = new Sale(List.of(new SaleItem(a, 2), new SaleItem(b, 3)));
        assertThat(sale.getTotal()).isEqualByComparingTo("35.00");
        a.update("A", "A", null, new BigDecimal("20.00"), 5);
        a.deactivate();
        assertThat(sale.getTotal()).isEqualByComparingTo("35.00");
        assertThat(sale.getItems().get(0).getUnitPrice()).isEqualByComparingTo("10.00");
    }
    @Test void invalidSalesAndItems() {
        assertThatThrownBy(() -> new Sale(List.of())).isInstanceOf(IllegalArgumentException.class);
        Product p = product("A", "10.00");
        assertThatThrownBy(() -> new SaleItem(p, 0)).isInstanceOf(IllegalArgumentException.class);
        p.deactivate();
        assertThatThrownBy(() -> new SaleItem(p, 1)).isInstanceOf(IllegalArgumentException.class);
    }
}
