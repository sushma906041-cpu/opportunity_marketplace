package main.java.com.platform.ecom.inventory.dto;

import java.time.LocalDateTime;

public record InventoryResponseDto(
        Long id,
        Long productId,
        String productName,
        Integer quantity,
        Integer reservedQuantity,
        Integer availableQuantity,
        Integer lowStockThreshold,
        boolean lowStock,
        LocalDateTime updatedAt
) {
}
