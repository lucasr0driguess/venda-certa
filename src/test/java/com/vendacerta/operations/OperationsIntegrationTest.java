package com.vendacerta.operations;

import com.vendacerta.product.model.*;
import com.vendacerta.inventory.model.*;
import com.vendacerta.sales.model.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.*;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OperationsIntegrationTest {
    @Autowired ProductRepository products;
    @Autowired SaleRepository sales;
    @Autowired SaleItemRepository items;
    @Autowired StockMovementRepository movements;
    @Autowired InventoryService inventory;
    @Autowired SaleService service;
    @Autowired MockMvc mvc;
    @Autowired PlatformTransactionManager transactionManager;
    @BeforeEach @AfterEach void clear() {
        movements.deleteAll(); items.deleteAll(); sales.deleteAll(); products.deleteAll();
    }
    Product product(String name, String price, int stock) {
        Product p = products.saveAndFlush(new Product(name, name, null, new BigDecimal(price), 5));
        if (stock > 0) inventory.enter(p.getId(), stock);
        return p;
    }
    SaleService.ItemCommand item(Product p, int n) { return new SaleService.ItemCommand(p.getId(), n); }
    @Test void rf05To08EntryAndLowStockBoundaries() throws Exception {
        Product p = product("A", "10.00", 10);
        mvc.perform(post("/api/inventory/entries").contentType(MediaType.APPLICATION_JSON)
            .content("{\"productId\":" + p.getId() + ",\"quantity\":5}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.quantity").value(15))
            .andExpect(jsonPath("$.lowStock").value(false));
        for (String invalid : List.of("0", "-1", "1.5", "2147483648", "null")) {
            mvc.perform(post("/api/inventory/entries").contentType(MediaType.APPLICATION_JSON)
                .content("{\"productId\":" + p.getId() + ",\"quantity\":" + invalid + "}"))
                .andExpect(status().isBadRequest());
        }
        assertThat(products.findById(p.getId()).orElseThrow().getStockQuantity()).isEqualTo(15);
        assertThat(movements.count()).isEqualTo(2);
        mvc.perform(get("/api/inventory")).andExpect(status().isOk())
            .andExpect(jsonPath("$[0].quantity").value(15));
        service.create(List.of(item(p, 10)));
        assertThat(inventory.list().get(0).lowStock()).isTrue();
    }
    @Test void rf07Entry20Plus10AndSale20Minus5() {
        Product p = product("A", "10.00", 20);
        assertThat(inventory.enter(p.getId(), 10).quantity()).isEqualTo(30);
        service.create(List.of(item(p, 10)));
        service.create(List.of(item(p, 5)));
        assertThat(products.findById(p.getId()).orElseThrow().getStockQuantity()).isEqualTo(15);
    }
    @Test void rf09Sale10Minus3AndInsufficientStock() {
        Product p = product("A", "10.00", 10);
        var sale = service.create(List.of(item(p, 3)));
        assertThat(service.detail(sale.id()).items()).hasSize(1);
        assertThat(products.findById(p.getId()).orElseThrow().getStockQuantity()).isEqualTo(7);
        assertThatThrownBy(() -> service.create(List.of(item(p, 8)))).hasMessageContaining("Estoque insuficiente");
        assertThat(sales.count()).isEqualTo(1);
        assertThat(movements.count()).isEqualTo(2);
    }
    @Test void rf09MultipleProductsRollbackAndDuplicateItems() {
        Product a = product("A", "10.00", 5), b = product("B", "5.00", 1);
        assertThatThrownBy(() -> service.create(List.of(item(a, 2), item(b, 3))))
            .hasMessageContaining("Estoque insuficiente");
        assertThat(products.findById(a.getId()).orElseThrow().getStockQuantity()).isEqualTo(5);
        assertThat(products.findById(b.getId()).orElseThrow().getStockQuantity()).isEqualTo(1);
        assertThat(sales.count()).isZero(); assertThat(items.count()).isZero();
        assertThat(movements.count()).isEqualTo(2);
        assertThatThrownBy(() -> service.create(List.of(item(a, 3), item(a, 3))))
            .hasMessageContaining("Estoque insuficiente");
    }
    @Test void rf10And11HistoryRetainsPriceAfterUpdateAndDeletion() {
        Product a = product("A", "10.00", 10), b = product("B", "5.00", 10);
        assertThat(service.list()).isEmpty();
        var sale = service.create(List.of(item(a, 2), item(b, 3)));
        assertThat(sale.total()).isEqualByComparingTo("35.00");
        a = products.findById(a.getId()).orElseThrow();
        a.update("A", "A", null, new BigDecimal("99.00"), 5); a.deactivate(); products.saveAndFlush(a);
        assertThat(service.detail(sale.id()).total()).isEqualByComparingTo("35.00");
        assertThat(service.detail(sale.id()).items().get(0).unitPrice()).isEqualByComparingTo("10.00");
        assertThat(service.list()).hasSize(1);
        assertThatThrownBy(() -> service.create(List.of(new SaleService.ItemCommand(sale.items().get(0).productId(), 1))))
            .isInstanceOf(ProductNotFoundException.class);
    }
    @Test void unexpectedFailureRollsBackEntryAndWholeSale() {
        Product a = product("A", "10.00", 10);
        TransactionTemplate tx = new TransactionTemplate(transactionManager);
        assertThatThrownBy(() -> tx.executeWithoutResult(status -> {
            inventory.enter(a.getId(), 5);
            throw new IllegalStateException("Falha simulada");
        })).isInstanceOf(IllegalStateException.class);
        assertThat(products.findById(a.getId()).orElseThrow().getStockQuantity()).isEqualTo(10);
        assertThatThrownBy(() -> tx.executeWithoutResult(status -> {
            service.create(List.of(item(a, 2)));
            throw new IllegalStateException("Falha simulada");
        })).isInstanceOf(IllegalStateException.class);
        assertThat(sales.count()).isZero(); assertThat(items.count()).isZero();
        assertThat(movements.count()).isEqualTo(1);
        assertThat(products.findById(a.getId()).orElseThrow().getStockQuantity()).isEqualTo(10);
    }
    @Test void concurrentSalesCannotOversell() throws Exception {
        Product p = product("A", "10.00", 5);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2), start = new CountDownLatch(1);
        Callable<Boolean> attempt = () -> {
            ready.countDown(); start.await(5, TimeUnit.SECONDS);
            try { service.create(List.of(item(p, 4))); return true; }
            catch (IllegalArgumentException e) { return false; }
        };
        try {
            Future<Boolean> first = executor.submit(attempt), second = executor.submit(attempt);
            assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue(); start.countDown();
            assertThat(List.of(first.get(15, TimeUnit.SECONDS), second.get(15, TimeUnit.SECONDS)))
                .containsExactlyInAnyOrder(true, false);
            assertThat(products.findById(p.getId()).orElseThrow().getStockQuantity()).isEqualTo(1);
            assertThat(sales.count()).isEqualTo(1); assertThat(items.count()).isEqualTo(1);
            assertThat(movements.count()).isEqualTo(2);
        } finally { start.countDown(); executor.shutdownNow(); }
    }
    @Test void rf09To11HttpValidationHistoryAndDetails() throws Exception {
        mvc.perform(get("/api/sales")).andExpect(status().isOk()).andExpect(content().json("[]"));
        Product p = product("A", "10.00", 10);
        for (String quantity : List.of("0", "-1", "1.5", "null")) {
            mvc.perform(post("/api/sales").contentType(MediaType.APPLICATION_JSON)
                .content("{\"items\":[{\"productId\":" + p.getId() + ",\"quantity\":" + quantity + "}]}"))
                .andExpect(status().isBadRequest());
        }
        mvc.perform(post("/api/sales").contentType(MediaType.APPLICATION_JSON).content("{\"items\":[]}"))
            .andExpect(status().isBadRequest());
        mvc.perform(post("/api/sales").contentType(MediaType.APPLICATION_JSON)
            .content("{\"items\":[{\"productId\":" + p.getId() + ",\"quantity\":3}]}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.total").value(30));
        Long id = service.list().get(0).id();
        mvc.perform(get("/api/sales/" + id)).andExpect(status().isOk())
            .andExpect(jsonPath("$.items[0].quantity").value(3)).andExpect(jsonPath("$.date").exists());
        mvc.perform(get("/api/sales/999999")).andExpect(status().isNotFound());
    }
}
