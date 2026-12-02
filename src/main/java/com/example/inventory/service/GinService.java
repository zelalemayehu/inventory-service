package com.example.inventory.service;

import com.example.inventory.dto.GinRequest;
import com.example.inventory.dto.GinResponse;

import java.util.List;

public interface GinService {

    /** Registers a GIN and decreases the stock of every product on it (fails if stock is insufficient). */
    GinResponse register(GinRequest request);

    GinResponse getById(Long id);

    List<GinResponse> getAll();
}
