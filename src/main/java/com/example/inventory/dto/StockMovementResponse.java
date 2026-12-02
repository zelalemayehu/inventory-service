package com.example.inventory.dto;

import com.example.inventory.entity.StockMovementType;

import java.math.BigDecimal;
import java.time.Instant;

public record StockMovementResponse(
        Long id,
        StockMovementType type,
        int quantity,
        int balanceAfter,
        BigDecimal unitCost,
        String grnNumber,
        String ginNumber,
        Instant createdAt) {
}
