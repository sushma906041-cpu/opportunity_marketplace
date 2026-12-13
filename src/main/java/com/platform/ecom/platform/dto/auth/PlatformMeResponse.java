package com.platform.ecom.platform.dto.auth;


import java.time.LocalDateTime;
import java.util.List;

public record PlatformMeResponse(

        Long id,
        String name,
        String email,
        boolean enabled,
        LocalDateTime createdAt
) {
}
