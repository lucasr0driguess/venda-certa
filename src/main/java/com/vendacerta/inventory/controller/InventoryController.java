package com.vendacerta.inventory.controller;
import com.vendacerta.inventory.model.InventoryService;
import com.vendacerta.shared.controller.QuantityRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;
@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
    private final InventoryService inventory;
    public InventoryController(InventoryService inventory) { this.inventory = inventory; }
    @GetMapping public List<InventoryService.StockView> list() { return inventory.list(); }
    @PostMapping("/entries") @ResponseStatus(HttpStatus.CREATED)
    public InventoryService.StockView enter(@Valid @RequestBody QuantityRequest request) {
        return inventory.enter(request.productId(), request.integerQuantity());
    }
}
