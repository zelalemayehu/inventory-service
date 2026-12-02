package com.example.inventory.service.impl;

import com.example.inventory.dto.GrnRequest;
import com.example.inventory.dto.GrnResponse;
import com.example.inventory.entity.Grn;
import com.example.inventory.entity.GrnItem;
import com.example.inventory.entity.Stock;
import com.example.inventory.entity.StockMovement;
import com.example.inventory.exception.ResourceNotFoundException;
import com.example.inventory.repository.GrnRepository;
import com.example.inventory.repository.StockMovementRepository;
import com.example.inventory.repository.StockRepository;
import com.example.inventory.service.GrnService;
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
public class GrnServiceImpl implements GrnService {

    private final GrnRepository grnRepository;
    private final StockRepository stockRepository;
    private final StockMovementRepository movementRepository;

    public GrnServiceImpl(GrnRepository grnRepository,
                          StockRepository stockRepository,
                          StockMovementRepository movementRepository) {
        this.grnRepository = grnRepository;
        this.stockRepository = stockRepository;
        this.movementRepository = movementRepository;
    }

    private record Applied(Stock stock, int quantity, BigDecimal unitCost, int balanceAfter) {
    }

    @Override
    @Transactional
    public GrnResponse register(GrnRequest request) {
        Grn grn = new Grn();
        grn.setGrnNumber(nextNumber());
        grn.setSupplier(request.supplier().trim());
        grn.setNotes(request.notes());
        grn.setReceivedAt(Instant.now());

        // Lock stock rows in ascending product id order to avoid deadlocks between concurrent notes.
        List<GrnRequest.Item> sorted = request.items().stream()
                .sorted(Comparator.comparing(GrnRequest.Item::productId))
                .toList();

        List<Applied> applied = new ArrayList<>();
        for (GrnRequest.Item line : sorted) {
            Stock stock = stockRepository.findByProductIdForUpdate(line.productId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product " + line.productId() + " not found"));
            stock.receive(line.quantity(), line.unitCost());

            GrnItem item = new GrnItem();
            item.setProduct(stock.getProduct());
            item.setQuantity(line.quantity());
            item.setUnitCost(line.unitCost());
            grn.addItem(item);

            applied.add(new Applied(stock, line.quantity(), line.unitCost(), stock.getQuantityOnHand()));
        }

        Grn saved = grnRepository.save(grn);

        // Ledger rows reference the persisted GRN.
        for (Applied a : applied) {
            movementRepository.save(StockMovement.in(a.stock(), a.quantity(), a.unitCost(), a.balanceAfter(), saved));
        }
        return toResponse(saved);
    }

    @Override
    public GrnResponse getById(Long id) {
        return grnRepository.findById(id)
                .map(GrnServiceImpl::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("GRN " + id + " not found"));
    }

    @Override
    public List<GrnResponse> getAll() {
        return grnRepository.findAll().stream().map(GrnServiceImpl::toResponse).toList();
    }

    private static String nextNumber() {
        return "GRN-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-"
                + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private static GrnResponse toResponse(Grn grn) {
        List<GrnResponse.Item> items = grn.getItems().stream().map(i -> new GrnResponse.Item(
                i.getProduct().getId(),
                i.getProduct().getSku(),
                i.getProduct().getName(),
                i.getQuantity(),
                i.getUnitCost(),
                i.getUnitCost().multiply(BigDecimal.valueOf(i.getQuantity())))).toList();
        BigDecimal total = items.stream().map(GrnResponse.Item::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new GrnResponse(grn.getId(), grn.getGrnNumber(), grn.getSupplier(), grn.getNotes(),
                grn.getReceivedAt(), total, items);
    }
}
