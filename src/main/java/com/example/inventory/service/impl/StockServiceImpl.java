package com.example.inventory.service.impl;

import com.example.inventory.dto.StockMovementResponse;
import com.example.inventory.dto.StockResponse;
import com.example.inventory.entity.Stock;
import com.example.inventory.entity.StockMovement;
import com.example.inventory.exception.ResourceNotFoundException;
import com.example.inventory.repository.StockMovementRepository;
import com.example.inventory.repository.StockRepository;
import com.example.inventory.service.StockService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class StockServiceImpl implements StockService {

    private final StockRepository stockRepository;
    private final StockMovementRepository movementRepository;

    public StockServiceImpl(StockRepository stockRepository, StockMovementRepository movementRepository) {
        this.stockRepository = stockRepository;
        this.movementRepository = movementRepository;
    }

    @Override
    public List<StockResponse> getAll() {
        return stockRepository.findAllWithProduct().stream().map(StockServiceImpl::toResponse).toList();
    }

    @Override
    public StockResponse getByProductId(Long productId) {
        return stockRepository.findByProductId(productId)
                .map(StockServiceImpl::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Stock for product " + productId + " not found"));
    }

    @Override
    public List<StockMovementResponse> getMovements(Long productId) {
        if (stockRepository.findByProductId(productId).isEmpty()) {
            throw new ResourceNotFoundException("Stock for product " + productId + " not found");
        }
        return movementRepository.findByStockProductIdOrderByIdDesc(productId).stream()
                .map(StockServiceImpl::toResponse).toList();
    }

    private static StockResponse toResponse(Stock s) {
        BigDecimal value = s.getAverageCost().multiply(BigDecimal.valueOf(s.getQuantityOnHand()));
        return new StockResponse(s.getId(), s.getProduct().getId(), s.getProduct().getSku(),
                s.getProduct().getName(), s.getQuantityOnHand(), s.getAverageCost(), value,
                s.getReorderLevel(), s.isLowStock(), s.getUpdatedAt());
    }

    private static StockMovementResponse toResponse(StockMovement m) {
        return new StockMovementResponse(m.getId(), m.getType(), m.getQuantity(), m.getBalanceAfter(),
                m.getUnitCost(),
                m.getGrn() != null ? m.getGrn().getGrnNumber() : null,
                m.getGin() != null ? m.getGin().getGinNumber() : null,
                m.getCreatedAt());
    }
}
