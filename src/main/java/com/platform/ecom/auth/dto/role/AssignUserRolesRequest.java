package com.platform.ecom.auth.dto.role;

import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record AssignUserRolesRequest(

        @NotNull
        Set<Long> roleIds
) {
}
