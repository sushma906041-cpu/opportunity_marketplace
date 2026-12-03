package main.java.com.platform.ecom.store.dto;

import main.java.com.platform.ecom.store.entity.StoreStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record StoreResponseDto (
        Long id,
        String name,
        String storeKey,
        String slug,
        String domain,
        StoreStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
