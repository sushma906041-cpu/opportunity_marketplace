package com.platform.ecom.website_developer.dto;

import com.platform.ecom.website_developer.entity.DeveloperStatus;

import java.time.LocalDateTime;

public record DeveloperResponse(

        Long id,
        String name,
        String email,
        Long createdByOwnerId,
        DeveloperStatus status,
        boolean emailVerified,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
