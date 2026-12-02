package com.example.inventory.controller;

import com.example.inventory.dto.StockMovementResponse;
import com.example.inventory.dto.StockResponse;
import com.example.inventory.service.StockService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stocks")
@Tag(name = "Stock", description = "Current stock and the GRN/GIN movement ledger")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @GetMapping
    @Operation(summary = "List stock of all products (quantity, average cost, value, low-stock flag)")
    public List<StockResponse> list() {
        return stockService.getAll();
    }

    @GetMapping("/product/{productId}")
    @Operation(summary = "Get stock of one product")
    public StockResponse get(@PathVariable Long productId) {
        return stockService.getByProductId(productId);
    }

    @GetMapping("/product/{productId}/movements")
    @Operation(summary = "Stock ledger of one product: every GRN (IN) and GIN (OUT), newest first")
    public List<StockMovementResponse> movements(@PathVariable Long productId) {
        return stockService.getMovements(productId);
    }
}
