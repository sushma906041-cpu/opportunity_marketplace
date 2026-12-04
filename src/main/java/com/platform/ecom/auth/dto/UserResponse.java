package com.platform.ecom.auth.dto;


import com.platform.ecom.auth.entity.Role;

public record UserResponse (
        Long id,
        String name,
        String email,
        Role role,
        boolean emailVerified
) {
}