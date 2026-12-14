package com.platform.ecom.auth.dto;

import com.platform.ecom.auth.dto.role.RoleResponse;
import java.util.Set;

public record AuthResponse(
        String accessToken,
        String tokenType,
        Long userId,
        String name,
        String email,
        Set<RoleResponse> role
) {
    public String getToken() {
        return accessToken;
    }

    public Long getId() {
        return userId;
    }
}