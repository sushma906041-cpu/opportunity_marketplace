package com.platform.ecom.discount.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ApplyDiscountRequest(

        @NotBlank
        String code,

        Long websiteSubscriptionId,

        Long developerSubscriptionId,

        @NotNull
        String idempotencyKey
){
}
