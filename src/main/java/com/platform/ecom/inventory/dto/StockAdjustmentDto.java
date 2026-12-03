package main.java.com.platform.ecom.inventory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StockAdjustmentDto(

        @NotNull
        @NotZero
        Integer quantityChange,

        @NotBlank
        @Size(max = 250)
        String reason
) {
}
