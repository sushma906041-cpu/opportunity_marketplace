package com.platform.ecom.website_owner.dto;

import java.time.LocalDateTime;

public record WebsiteOwnerResponse(
        Long id,
        String name,
        String email,
        boolean enabled,
        boolean emailVerified,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
