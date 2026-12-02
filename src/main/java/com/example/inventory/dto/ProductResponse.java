package com.example.inventory.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(
        Long id,
        String sku,
        String name,
        String description,
        BigDecimal unitPrice,
        int quantityOnHand,
        Instant createdAt,
        Instant updatedAt) {
}
