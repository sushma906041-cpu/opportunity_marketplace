package com.platform.ecom.platformAuth.dto;

import com.platform.ecom.auth.entity.Role;

import java.util.Set;

public record OwnerAuthResponse(
        String accessToken,
        String tokenType,
        Long userId,
        String name,
        String email,
        String role
) {}
