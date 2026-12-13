package com.platform.ecom.cart.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record CartResponseDto(

        Long id,
        Long websiteId,
        Long userId,
        List<CartItemResponseDto> items,
        int totalItems,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
