package com.example.inventory.service;

import com.example.inventory.dto.GrnRequest;
import com.example.inventory.dto.GrnResponse;

import java.util.List;

public interface GrnService {

    /** Registers a GRN and increases the stock of every product on it. */
    GrnResponse register(GrnRequest request);

    GrnResponse getById(Long id);

    List<GrnResponse> getAll();
}
