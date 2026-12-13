package com.platform.ecom.auth.dto.role;

import com.platform.ecom.auth.dto.permission.PermissionResponse;

import java.time.LocalDateTime;
import java.util.Set;

public record RoleResponse(

        Long id,
        Long websiteId,
        String name,
        String roleCode,
        String description,
        boolean enabled,
        boolean systemRole,
        Set<PermissionResponse> permissions,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
