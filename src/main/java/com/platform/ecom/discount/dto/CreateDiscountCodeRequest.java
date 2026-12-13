package com.platform.ecom.discount.dto;

import com.platform.ecom.discount.entity.DiscountType;
import com.platform.ecom.subscription.entity.PlanType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CreateDiscountCodeRequest (

        String code,

        String description,

        @NotNull
        DiscountType discountType,

        @NotNull
        @DecimalMin("0.01")
        BigDecimal discountValue,

        // Null means applicable to both types.
        PlanType applicablePlanType,

        @NotNull
        LocalDateTime validFrom,

        @NotNull
        LocalDateTime validUntil,

        @Positive
        Long maxUsage,

        @Positive
        Long maxUsagePerAccount

) {}
