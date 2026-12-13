package com.platform.ecom.discount.dto;

import com.platform.ecom.discount.entity.DiscountType;
import com.platform.ecom.subscription.entity.PlanType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DiscountCodeResponse(

        Long id,
        String code,
        String description,
        DiscountType discountType,
        BigDecimal discountValue,
        PlanType applicablePlanType,
        LocalDateTime validFrom,
        LocalDateTime validUntil,
        Long maxUsage,
        Long maxUsagePerAccount,
        Boolean active,
        LocalDateTime createdAt
) {
}
