package com.medistore.medistore.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/** Request payload for creating an order. */
public class OrderCreateDTO {

    @NotNull
    public Long userId;

    @NotEmpty
    public List<Item> items;

    public static class Item {
        @NotNull
        public Long inventoryId;

        @Min(1)
        public int quantity;
    }
}
