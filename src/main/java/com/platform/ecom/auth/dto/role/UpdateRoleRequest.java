package com.platform.ecom.auth.dto.role;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateRoleRequest(

        @NotBlank
        @Size(max = 100)
        String name,

        @NotBlank
        @Size(max = 50)
        String roleCode,

        @Size(max = 255)
        String description,

        Boolean enabled
) {
}
