package main.java.com.platform.ecom.inventory.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record InventoryCreateDto(
        @NotNull
        @Min(0)
        Integer initialQuantity,

        @NotNull
        @Min(0)
        Integer lowStockThreshold
) {
}
