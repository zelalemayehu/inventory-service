package com.example.inventory.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

public record GinRequest(
        @NotBlank @Size(max = 200) String recipient,
        @Size(max = 1000) String reason,
        @NotEmpty @Valid List<Item> items) {

    public record Item(
            @NotNull Long productId,
            @Positive int quantity) {
    }
}
