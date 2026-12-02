package com.example.inventory.service;

import com.example.inventory.dto.GinRequest;
import com.example.inventory.dto.GrnRequest;
import com.example.inventory.entity.Gin;
import com.example.inventory.entity.Grn;
import com.example.inventory.entity.Product;
import com.example.inventory.entity.Stock;
import com.example.inventory.entity.StockMovement;
import com.example.inventory.entity.StockMovementType;
import com.example.inventory.exception.InsufficientStockException;
import com.example.inventory.repository.GinRepository;
import com.example.inventory.repository.GrnRepository;
import com.example.inventory.repository.StockMovementRepository;
import com.example.inventory.repository.StockRepository;
import com.example.inventory.service.impl.GinServiceImpl;
import com.example.inventory.service.impl.GrnServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GrnGinServiceTest {

    private final StockRepository stockRepository = mock(StockRepository.class);
    private final StockMovementRepository movementRepository = mock(StockMovementRepository.class);
    private final GrnRepository grnRepository = mock(GrnRepository.class);
    private final GinRepository ginRepository = mock(GinRepository.class);

    private Stock stock(int qty, String avgCost) {
        Product p = new Product();
        p.setId(1L);
        p.setSku("SKU-1");
        p.setName("Widget");
        p.setUnitPrice(BigDecimal.TEN);

        Stock s = new Stock();
        s.setProduct(p);
        s.setQuantityOnHand(qty);
        s.setAverageCost(new BigDecimal(avgCost));
        when(stockRepository.findByProductIdForUpdate(1L)).thenReturn(Optional.of(s));
        return s;
    }

    @Test
    void grnIncreasesStockUpdatesAverageCostAndWritesMovement() {
        Stock s = stock(10, "2.0000");
        when(grnRepository.save(any(Grn.class))).thenAnswer(inv -> inv.getArgument(0));

        new GrnServiceImpl(grnRepository, stockRepository, movementRepository).register(new GrnRequest(
                "ACME", null, List.of(new GrnRequest.Item(1L, 10, new BigDecimal("4.00")))));

        assertEquals(20, s.getQuantityOnHand());
        assertEquals(0, new BigDecimal("3.0000").compareTo(s.getAverageCost())); // (10*2 + 10*4) / 20

        ArgumentCaptor<StockMovement> captor = ArgumentCaptor.forClass(StockMovement.class);
        verify(movementRepository).save(captor.capture());
        assertEquals(StockMovementType.IN, captor.getValue().getType());
        assertEquals(20, captor.getValue().getBalanceAfter());
        assertNotNull(captor.getValue().getGrn());
    }

    @Test
    void ginDecreasesStockAndWritesMovement() {
        Stock s = stock(30, "2.5000");
        when(ginRepository.save(any(Gin.class))).thenAnswer(inv -> inv.getArgument(0));

        new GinServiceImpl(ginRepository, stockRepository, movementRepository).register(new GinRequest(
                "Customer A", "Sale", List.of(new GinRequest.Item(1L, 12))));

        assertEquals(18, s.getQuantityOnHand());

        ArgumentCaptor<StockMovement> captor = ArgumentCaptor.forClass(StockMovement.class);
        verify(movementRepository).save(captor.capture());
        assertEquals(StockMovementType.OUT, captor.getValue().getType());
        assertEquals(18, captor.getValue().getBalanceAfter());
        assertNotNull(captor.getValue().getGin());
    }

    @Test
    void ginRejectsWhenStockInsufficient() {
        Stock s = stock(3, "2.0000");

        assertThrows(InsufficientStockException.class, () ->
                new GinServiceImpl(ginRepository, stockRepository, movementRepository).register(new GinRequest(
                        "Customer A", null, List.of(new GinRequest.Item(1L, 10)))));

        assertEquals(3, s.getQuantityOnHand());
        Mockito.verifyNoInteractions(ginRepository, movementRepository);
    }
}
