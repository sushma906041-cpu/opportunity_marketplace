package com.platform.ecom.auth.dto.permission;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;
import java.util.Set;

public record UpdateRolePermissionsRequest(

        @NotNull
        @NotEmpty
        Set<@NotNull @Positive Long> permissionIds
) {
}
