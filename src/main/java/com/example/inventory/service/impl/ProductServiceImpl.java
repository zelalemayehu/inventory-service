package com.example.inventory.service.impl;

import com.example.inventory.dto.ProductRequest;
import com.example.inventory.dto.ProductResponse;
import com.example.inventory.entity.Product;
import com.example.inventory.entity.Stock;
import com.example.inventory.exception.DuplicateResourceException;
import com.example.inventory.exception.ResourceNotFoundException;
import com.example.inventory.repository.ProductRepository;
import com.example.inventory.repository.StockRepository;
import com.example.inventory.service.ProductService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final StockRepository stockRepository;

    public ProductServiceImpl(ProductRepository productRepository, StockRepository stockRepository) {
        this.productRepository = productRepository;
        this.stockRepository = stockRepository;
    }

    @Override
    @Transactional
    public ProductResponse register(ProductRequest request) {
        String sku = request.sku().trim();
        if (productRepository.existsBySku(sku)) {
            throw new DuplicateResourceException("Product with SKU '" + sku + "' already exists");
        }
        Product product = new Product();
        product.setSku(sku);
        product.setName(request.name().trim());
        product.setDescription(request.description());
        product.setUnitPrice(request.unitPrice());
        product = productRepository.save(product);

        // Every product gets its stock record immediately, starting at zero.
        Stock stock = new Stock();
        stock.setProduct(product);
        stock.setReorderLevel(request.reorderLevel() == null ? 0 : request.reorderLevel());
        stockRepository.save(stock);

        return toResponse(product, 0);
    }

    @Override
    public ProductResponse getById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product " + id + " not found"));
        int qty = stockRepository.findByProductId(id).map(Stock::getQuantityOnHand).orElse(0);
        return toResponse(product, qty);
    }

    @Override
    public List<ProductResponse> getAll() {
        Map<Long, Integer> qtyByProduct = stockRepository.findAll().stream()
                .collect(Collectors.toMap(s -> s.getProduct().getId(), Stock::getQuantityOnHand));
        return productRepository.findAll().stream()
                .map(p -> toResponse(p, qtyByProduct.getOrDefault(p.getId(), 0)))
                .toList();
    }

    private static ProductResponse toResponse(Product p, int quantityOnHand) {
        return new ProductResponse(p.getId(), p.getSku(), p.getName(), p.getDescription(),
                p.getUnitPrice(), quantityOnHand, p.getCreatedAt(), p.getUpdatedAt());
    }
}
