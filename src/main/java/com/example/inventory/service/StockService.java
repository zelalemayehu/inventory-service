package com.example.inventory.service;

import com.example.inventory.dto.StockMovementResponse;
import com.example.inventory.dto.StockResponse;

import java.util.List;

public interface StockService {

    List<StockResponse> getAll();

    StockResponse getByProductId(Long productId);

    /** Ledger of every GRN (IN) and GIN (OUT) that touched the product's stock, newest first. */
    List<StockMovementResponse> getMovements(Long productId);
}
