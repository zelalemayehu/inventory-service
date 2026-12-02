package com.example.inventory.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** Goods Issue Note - stock going OUT (sale, transfer, damage, ...). */
@Entity
@Table(name = "gins")
public class Gin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "gin_number", nullable = false, unique = true, length = 40)
    private String ginNumber;

    @Column(nullable = false, length = 200)
    private String recipient;

    @Column(length = 1000)
    private String reason;

    @Column(name = "issued_at", nullable = false)
    private Instant issuedAt;

    @OneToMany(mappedBy = "gin", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GinItem> items = new ArrayList<>();

    public void addItem(GinItem item) {
        item.setGin(this);
        items.add(item);
    }

    public Long getId() { return id; }
    public String getGinNumber() { return ginNumber; }
    public void setGinNumber(String ginNumber) { this.ginNumber = ginNumber; }
    public String getRecipient() { return recipient; }
    public void setRecipient(String recipient) { this.recipient = recipient; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public Instant getIssuedAt() { return issuedAt; }
    public void setIssuedAt(Instant issuedAt) { this.issuedAt = issuedAt; }
    public List<GinItem> getItems() { return items; }
}
