package com.platform.ecom.subscription.dto;

import com.platform.ecom.subscription.entity.BillingInterval;
import com.platform.ecom.subscription.entity.PlanType;
import com.platform.ecom.subscription.entity.SubscriptionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SubscriptionResponse(
        Long id,
        Long subjectId,
        Long planId,
        String planName,
        PlanType planType,
        SubscriptionStatus status,
        BigDecimal basePrice,
        String currency,
        BillingInterval billingInterval,
        LocalDateTime startDate,
        LocalDateTime endDate,
        LocalDateTime nextBillingDate,
        Boolean autoRenew,
        LocalDateTime createdAt
) {
}
