package com.platform.ecom.website.website.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TransferWebsiteOwnershipRequest {

    @NotNull
    private Long newOwnerId;
}
