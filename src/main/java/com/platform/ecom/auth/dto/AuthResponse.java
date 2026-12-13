
package com.platform.ecom.auth.dto;

import com.platform.ecom.auth.entity.Role;

import java.util.Set;

public record AuthResponse(
        String accessToken,
        String tokenType,
        Long userId,
        String name,
        String email,
        Set<Role> role
) {
    // Backward-compatible accessor methods
    public String getToken() {
        return accessToken;
    }

    public Long getId() {
        return userId;
    }
}
