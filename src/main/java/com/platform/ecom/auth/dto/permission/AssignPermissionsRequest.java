package com.platform.ecom.auth.dto.permission;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record AssignPermissionsRequest (

        @NotNull
        @NotEmpty
        List<Long> permissionIds

){
}
