package com.platform.ecom.subscription.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record PlanFeatureRequest(
        @NotBlank
        String featureCode,

        String resourceCode,

        @NotNull
        @PositiveOrZero
        Long includedQuantity,

        @NotBlank
        String unit,

        @NotNull
        @Positive
        Long overageUnitSize,

        @NotNull
        @DecimalMin("0.0")
        BigDecimal overageUnitPrice,


        @NotNull
        Boolean overageAllowed


) {
}
