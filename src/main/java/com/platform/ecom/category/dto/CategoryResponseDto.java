package com.platform.ecom.category.dto;

import com.platform.ecom.category.entity.CategoryStatus;

import java.time.LocalDateTime;

public record CategoryResponseDto(
        Long id,
        String name,
        String slug,
        String description,
        CategoryStatus status,
        String rejectionReason,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
