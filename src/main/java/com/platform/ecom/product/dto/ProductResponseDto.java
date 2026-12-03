package main.java.com.platform.ecom.product.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ProductResponseDto(
        Long id,
        String name,
        String slug,
        String sku,
        String description,
        BigDecimal price,
        BigDecimal compareAtPrice,
        List<String> imageUrls,
        Long categoryId,
        String categoryName,
        boolean active,
        boolean featured,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
