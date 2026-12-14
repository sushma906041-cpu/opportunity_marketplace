package com.platform.ecom.auth.dto;


import com.platform.ecom.auth.dto.role.RoleResponse;
import com.platform.ecom.auth.entity.Role;

import java.util.Set;

public record UserResponse (
        Long id,
        String name,
        String email,
        Set<RoleResponse> role,
        boolean emailVerified
) {
}