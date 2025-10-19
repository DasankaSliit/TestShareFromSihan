package com.medistore.medistore.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "inventory", indexes = {
        @Index(name = "idx_inventory_code", columnList = "medicine_code", unique = true),
        @Index(name = "idx_inventory_category", columnList = "category")
})
public class Inventory {

    public enum Status { IN_STOCK, LOW_STOCK, OUT_OF_STOCK, EXPIRING_SOON }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "medicine_code", nullable = false, length = 64, unique = true)
    private String medicineCode;

    @Column(nullable = false, length = 128)
    private String name;

    @Column(length = 64)
    private String category;

    @Column(nullable = false)
    private int stock;

    @Column(name = "min_stock", nullable = false)
    private int minStock;

    @Column(precision = 12, scale = 2)
    private BigDecimal price;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Enumerated(EnumType.STRING)
    @Column(length = 32, nullable = false)
    private Status status = Status.IN_STOCK;

    // ===== getters/setters =====
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMedicineCode() { return medicineCode; }
    public void setMedicineCode(String medicineCode) { this.medicineCode = medicineCode; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public int getMinStock() { return minStock; }
    public void setMinStock(int minStock) { this.minStock = minStock; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    /** Recompute status based on stock and expiry threshold. */
    public void recalcStatus(LocalDate today, int expiringSoonDays) {
        if (stock <= 0) {
            status = Status.OUT_OF_STOCK;
            return;
        }
        boolean expSoon = (expiryDate != null) &&
                !expiryDate.isBefore(today) &&
                !expiryDate.isAfter(today.plusDays(expiringSoonDays));
        if (expSoon) {
            status = Status.EXPIRING_SOON;
            return;
        }
        if (stock < minStock) {
            status = Status.LOW_STOCK;
            return;
        }
        status = Status.IN_STOCK;
    }
}

