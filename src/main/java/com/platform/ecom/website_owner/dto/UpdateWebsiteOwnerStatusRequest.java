package com.platform.ecom.website_owner.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateWebsiteOwnerStatusRequest (

        @NotNull
        Boolean enabled
){
}
