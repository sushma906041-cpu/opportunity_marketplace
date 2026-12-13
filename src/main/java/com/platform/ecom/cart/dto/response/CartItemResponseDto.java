package com.platform.ecom.cart.dto.response;

import java.time.LocalDateTime;

public record CartItemResponseDto(

        Long id,
        Long opportunityId,
        String opportunityTitle,
        String opportunitySlug,
        String shortDescription,
        LocalDateTime addedAt
) {
}
