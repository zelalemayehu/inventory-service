package com.example.inventory.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record StockResponse(
        Long stockId,
        Long productId,
        String sku,
        String productName,
        int quantityOnHand,
        BigDecimal averageCost,
        BigDecimal stockValue,
        int reorderLevel,
        boolean lowStock,
        Instant updatedAt) {
}
