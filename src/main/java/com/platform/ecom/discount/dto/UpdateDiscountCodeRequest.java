package com.platform.ecom.discount.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record UpdateDiscountCodeRequest(

        @NotBlank
        String description,

        @NotNull
        @DecimalMin("0.01")
        BigDecimal discountValue,

        @NotNull
        LocalDateTime validFrom,

        @NotNull
        LocalDateTime validUntil,

        @Positive
        Long maxUsage,

        @Positive
        Long maxUsagePerAccount

) {
}
