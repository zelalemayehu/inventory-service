package com.example.inventory.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * Ledger row: one per GRN line (IN) or GIN line (OUT).
 * Exactly one of {@code grn} / {@code gin} is set.
 */
@Entity
@Table(name = "stock_movements")
public class StockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stock_id", nullable = false)
    private Stock stock;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private StockMovementType type;

    @Column(nullable = false)
    private int quantity;

    @Column(name = "balance_after", nullable = false)
    private int balanceAfter;

    @Column(name = "unit_cost", nullable = false, precision = 15, scale = 4)
    private BigDecimal unitCost;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grn_id")
    private Grn grn;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gin_id")
    private Gin gin;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }

    public static StockMovement in(Stock stock, int quantity, BigDecimal unitCost, int balanceAfter, Grn grn) {
        StockMovement m = new StockMovement();
        m.stock = stock;
        m.type = StockMovementType.IN;
        m.quantity = quantity;
        m.unitCost = unitCost;
        m.balanceAfter = balanceAfter;
        m.grn = grn;
        return m;
    }

    public static StockMovement out(Stock stock, int quantity, BigDecimal unitCost, int balanceAfter, Gin gin) {
        StockMovement m = new StockMovement();
        m.stock = stock;
        m.type = StockMovementType.OUT;
        m.quantity = quantity;
        m.unitCost = unitCost;
        m.balanceAfter = balanceAfter;
        m.gin = gin;
        return m;
    }

    public Long getId() { return id; }
    public Stock getStock() { return stock; }
    public StockMovementType getType() { return type; }
    public int getQuantity() { return quantity; }
    public int getBalanceAfter() { return balanceAfter; }
    public BigDecimal getUnitCost() { return unitCost; }
    public Grn getGrn() { return grn; }
    public Gin getGin() { return gin; }
    public Instant getCreatedAt() { return createdAt; }
}
