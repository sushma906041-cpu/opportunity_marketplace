package com.platform.ecom.category.dto.response;

import com.platform.ecom.category.entity.CategoryStatus;

import java.time.LocalDateTime;

public record CategoryResponseDto (

        Long id,

        Long websiteId,

        String name,

        String slug,

        String description,

        Long createdById,

        CategoryStatus status,

        Long reviewedById,

        LocalDateTime reviewedAt,

        String rejectionReason,

        LocalDateTime createdAt,

        LocalDateTime updatedAt
) {
}
