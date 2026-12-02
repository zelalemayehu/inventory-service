package com.example.inventory.service;

import com.example.inventory.dto.ProductRequest;
import com.example.inventory.dto.ProductResponse;

import java.util.List;

public interface ProductService {

    ProductResponse register(ProductRequest request);

    ProductResponse getById(Long id);

    List<ProductResponse> getAll();
}
