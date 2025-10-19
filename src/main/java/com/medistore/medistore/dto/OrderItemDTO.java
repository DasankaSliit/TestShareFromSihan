package com.medistore.medistore.dto;

import java.math.BigDecimal;

public class OrderItemDTO {
    public Long id;
    public Long inventoryId;
    public int quantity;
    public BigDecimal unitPrice;   // optional in request; server can fill from Inventory
    public BigDecimal lineTotal;   // server calculates

    public OrderItemDTO() {}

    public OrderItemDTO(Long id, Long inventoryId, int quantity,
                        BigDecimal unitPrice, BigDecimal lineTotal) {
        this.id = id;
        this.inventoryId = inventoryId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.lineTotal = lineTotal;
    }
}
