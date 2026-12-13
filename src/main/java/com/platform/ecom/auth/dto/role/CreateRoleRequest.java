package com.platform.ecom.auth.dto.role;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record CreateRoleRequest (

        @NotBlank
        @Size(min = 2, max = 100)
        String name,

        @NotBlank
        @Size(max = 50)
        String roleCode,

        @Size(max = 255)
        String description,

        Set<Long> permissionIds

) {}

