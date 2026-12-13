package com.platform.ecom.auth.dto.permission;

public record PermissionResponse(

        Long id,
        String permissionKey,
        String description,
        String module
) {
}
