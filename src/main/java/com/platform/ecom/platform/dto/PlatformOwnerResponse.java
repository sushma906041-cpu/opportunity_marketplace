package com.platform.ecom.platform.dto;

import java.time.LocalDateTime;

public record PlatformOwnerResponse (
        Long id,
        String name,
        String email,
        boolean enabled,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
){
}
