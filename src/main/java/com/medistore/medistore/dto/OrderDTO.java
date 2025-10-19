package com.medistore.medistore.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Response DTO returned by order endpoints. */
public class OrderDTO {
    public Long id;
    public Long userId;
    public LocalDateTime createdAt;
    public BigDecimal total;
    public List<Item> items;

    public static class Item {
        public Long id;
        public Long inventoryId;
        public String inventoryCode;
        public String inventoryName;
        public int quantity;
        public BigDecimal unitPrice;
        public BigDecimal lineTotal;
    }
}
