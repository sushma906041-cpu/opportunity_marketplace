package com.platform.ecom.subscription.dto;

import com.platform.ecom.subscription.dto.platform.PlanFeatureResponse;
import com.platform.ecom.subscription.entity.BillingInterval;
import com.platform.ecom.subscription.entity.PlanType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record SubscriptionPlanResponse (

        Long id,
        String planName,
        String planCode,
        Integer version,
        PlanType planType,
        String description,
        BigDecimal basePrice,
        String currency,
        BillingInterval billingInterval,
        Boolean active,
        List<PlanFeatureResponse> features,
        LocalDateTime createdAt

) {}

