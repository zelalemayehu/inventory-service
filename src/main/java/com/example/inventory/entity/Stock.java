package com.example.inventory.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;

/** Current stock position of one product. Changed only by GRN (in) and GIN (out). */
@Entity
@Table(name = "stocks")
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false, unique = true)
    private Product product;

    @Column(name = "quantity_on_hand", nullable = false)
    private int quantityOnHand;

    /** Weighted-average unit cost, recalculated on every GRN. */
    @Column(name = "average_cost", nullable = false, precision = 15, scale = 4)
    private BigDecimal averageCost = BigDecimal.ZERO;

    @Column(name = "reorder_level", nullable = false)
    private int reorderLevel;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private Long version;

    @PrePersist
    @PreUpdate
    void touch() {
        updatedAt = Instant.now();
    }

    /** Stock in: adds quantity and recalculates the weighted-average cost. */
    public void receive(int quantity, BigDecimal unitCost) {
        BigDecimal currentValue = averageCost.multiply(BigDecimal.valueOf(quantityOnHand));
        BigDecimal incomingValue = unitCost.multiply(BigDecimal.valueOf(quantity));
        int newQuantity = quantityOnHand + quantity;
        this.averageCost = currentValue.add(incomingValue)
                .divide(BigDecimal.valueOf(newQuantity), 4, RoundingMode.HALF_UP);
        this.quantityOnHand = newQuantity;
    }

    /** Stock out: caller must check availability first. Average cost is unchanged. */
    public void issue(int quantity) {
        this.quantityOnHand -= quantity;
    }

    public boolean isLowStock() {
        return quantityOnHand <= reorderLevel;
    }

    public Long getId() { return id; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public int getQuantityOnHand() { return quantityOnHand; }
    public void setQuantityOnHand(int quantityOnHand) { this.quantityOnHand = quantityOnHand; }
    public BigDecimal getAverageCost() { return averageCost; }
    public void setAverageCost(BigDecimal averageCost) { this.averageCost = averageCost; }
    public int getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(int reorderLevel) { this.reorderLevel = reorderLevel; }
    public Instant getUpdatedAt() { return updatedAt; }
}
