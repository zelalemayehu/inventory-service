package com.example.inventory.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record GrnResponse(
        Long id,
        String grnNumber,
        String supplier,
        String notes,
        Instant receivedAt,
        BigDecimal totalCost,
        List<Item> items) {

    public record Item(
            Long productId,
            String sku,
            String productName,
            int quantity,
            BigDecimal unitCost,
            BigDecimal lineTotal) {
    }
}
