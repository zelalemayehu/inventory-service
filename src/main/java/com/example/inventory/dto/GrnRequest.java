package com.example.inventory.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public record GrnRequest(
        @NotBlank @Size(max = 200) String supplier,
        @Size(max = 1000) String notes,
        @NotEmpty @Valid List<Item> items) {

    public record Item(
            @NotNull Long productId,
            @Positive int quantity,
            @NotNull @DecimalMin("0.00") BigDecimal unitCost) {
    }
}
