package com.platform.ecom.cart.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AddCartItemRequest(

        @NotNull(message = "Opportunity ID is required")
        @Positive(message = "Opportunity ID must be positive")
        Long opportunityId
) {
}
