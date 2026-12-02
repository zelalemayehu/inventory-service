package com.example.inventory.dto;

import java.time.Instant;
import java.util.List;

public record GinResponse(
        Long id,
        String ginNumber,
        String recipient,
        String reason,
        Instant issuedAt,
        List<Item> items) {

    public record Item(
            Long productId,
            String sku,
            String productName,
            int quantity) {
    }
}
