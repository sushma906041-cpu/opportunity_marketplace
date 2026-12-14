package com.platform.ecom.auth.dto.role;

import com.platform.ecom.auth.dto.permission.PermissionResponse;
import com.platform.ecom.auth.entity.Role;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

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

    public static RoleResponse from(Role role) {
        return new RoleResponse(
                role.getId(),
                role.getWebsite().getId(),
                role.getName(),
                role.getRoleCode(),
                role.getDescription(),
                role.isEnabled(),
                role.isSystemRole(),
                role.getPermissions().stream()
                        .map(permission -> new PermissionResponse(
                                permission.getId(),
                                permission.getPermissionKey(),
                                permission.getDescription(),
                                permission.getModule()
                        ))
                        .collect(Collectors.toSet()),
                role.getCreatedAt(),
                role.getUpdatedAt()
        );
    }
}