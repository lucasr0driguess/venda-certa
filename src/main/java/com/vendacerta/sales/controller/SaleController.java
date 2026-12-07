package com.vendacerta.sales.controller;
import com.vendacerta.sales.model.SaleService;
import com.vendacerta.shared.controller.QuantityRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;
@RestController
@RequestMapping("/api/sales")
public class SaleController {
    private final SaleService sales;
    public SaleController(SaleService sales) { this.sales = sales; }
    public record SaleRequest(@NotEmpty List<@NotNull @Valid QuantityRequest> items) {}
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public SaleService.SaleView create(@Valid @RequestBody SaleRequest request) {
        return sales.create(request.items().stream().map(i ->
                new SaleService.ItemCommand(i.productId(), i.integerQuantity())).toList());
    }
    @GetMapping public List<SaleService.SaleView> list() { return sales.list(); }
    @GetMapping("/{id}") public SaleService.SaleView detail(@PathVariable Long id) { return sales.detail(id); }
}
