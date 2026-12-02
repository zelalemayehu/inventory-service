package com.example.inventory.service.impl;

import com.example.inventory.dto.GinRequest;
import com.example.inventory.dto.GinResponse;
import com.example.inventory.entity.Gin;
import com.example.inventory.entity.GinItem;
import com.example.inventory.entity.Stock;
import com.example.inventory.entity.StockMovement;
import com.example.inventory.exception.InsufficientStockException;
import com.example.inventory.exception.ResourceNotFoundException;
import com.example.inventory.repository.GinRepository;
import com.example.inventory.repository.StockMovementRepository;
import com.example.inventory.repository.StockRepository;
import com.example.inventory.service.GinService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class GinServiceImpl implements GinService {

    private final GinRepository ginRepository;
    private final StockRepository stockRepository;
    private final StockMovementRepository movementRepository;

    public GinServiceImpl(GinRepository ginRepository,
                          StockRepository stockRepository,
                          StockMovementRepository movementRepository) {
        this.ginRepository = ginRepository;
        this.stockRepository = stockRepository;
        this.movementRepository = movementRepository;
    }

    private record Applied(Stock stock, int quantity, BigDecimal unitCost, int balanceAfter) {
    }

    @Override
    @Transactional
    public GinResponse register(GinRequest request) {
        Gin gin = new Gin();
        gin.setGinNumber(nextNumber());
        gin.setRecipient(request.recipient().trim());
        gin.setReason(request.reason());
        gin.setIssuedAt(Instant.now());

        // Lock stock rows in ascending product id order to avoid deadlocks between concurrent notes.
        List<GinRequest.Item> sorted = request.items().stream()
                .sorted(Comparator.comparing(GinRequest.Item::productId))
                .toList();

        List<Applied> applied = new ArrayList<>();
        for (GinRequest.Item line : sorted) {
            Stock stock = stockRepository.findByProductIdForUpdate(line.productId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product " + line.productId() + " not found"));

            if (stock.getQuantityOnHand() < line.quantity()) {
                // Throwing rolls back the whole transaction, so no partial issue is ever saved.
                throw new InsufficientStockException("Insufficient stock for SKU '" + stock.getProduct().getSku()
                        + "': requested " + line.quantity() + ", available " + stock.getQuantityOnHand());
            }
            stock.issue(line.quantity());

            GinItem item = new GinItem();
            item.setProduct(stock.getProduct());
            item.setQuantity(line.quantity());
            gin.addItem(item);

            applied.add(new Applied(stock, line.quantity(), stock.getAverageCost(), stock.getQuantityOnHand()));
        }

        Gin saved = ginRepository.save(gin);

        // Ledger rows reference the persisted GIN.
        for (Applied a : applied) {
            movementRepository.save(StockMovement.out(a.stock(), a.quantity(), a.unitCost(), a.balanceAfter(), saved));
        }
        return toResponse(saved);
    }

    @Override
    public GinResponse getById(Long id) {
        return ginRepository.findById(id)
                .map(GinServiceImpl::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("GIN " + id + " not found"));
    }

    @Override
    public List<GinResponse> getAll() {
        return ginRepository.findAll().stream().map(GinServiceImpl::toResponse).toList();
    }

    private static String nextNumber() {
        return "GIN-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-"
                + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private static GinResponse toResponse(Gin gin) {
        List<GinResponse.Item> items = gin.getItems().stream().map(i -> new GinResponse.Item(
                i.getProduct().getId(),
                i.getProduct().getSku(),
                i.getProduct().getName(),
                i.getQuantity())).toList();
        return new GinResponse(gin.getId(), gin.getGinNumber(), gin.getRecipient(), gin.getReason(),
                gin.getIssuedAt(), items);
    }
}
