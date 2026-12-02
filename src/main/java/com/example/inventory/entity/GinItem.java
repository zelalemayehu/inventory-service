package com.example.inventory.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "gin_items")
public class GinItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "gin_id", nullable = false)
    private Gin gin;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private int quantity;

    public Long getId() { return id; }
    public Gin getGin() { return gin; }
    public void setGin(Gin gin) { this.gin = gin; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
