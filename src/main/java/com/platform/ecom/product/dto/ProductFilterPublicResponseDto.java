package main.java.com.platform.ecom.product.dto;

import java.math.BigDecimal;
import java.util.List;

public record ProductFilterPublicResponseDto(
        Long id,
        String name,
        String slug,
        String description,
        BigDecimal price,
        BigDecimal compareAtPrice,
        List<String> imageUrls,
        Long categoryId,
        String categoryName,
        String categorySlug,
        boolean featured
) {
}
