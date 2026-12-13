package com.platform.ecom.website_developer.dto;

import com.platform.ecom.website_developer.entity.DeveloperStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateDeveloperStatusRequest (
        @NotNull
        DeveloperStatus status
){
}
