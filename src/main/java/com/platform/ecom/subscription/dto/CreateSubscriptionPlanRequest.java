package com.platform.ecom.subscription.dto;

import com.platform.ecom.subscription.entity.BillingInterval;
import com.platform.ecom.subscription.entity.PlanType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record CreateSubscriptionPlanRequest(
        @NotBlank
        String planName,

        @NotBlank
        String planCode,

        @NotNull
        PlanType planType,

        String description,

        @NotNull
        @DecimalMin("0.0")
        BigDecimal basePrice,

        @NotBlank
        String currency,

        @NotNull
        BillingInterval billingInterval,

        @NotEmpty
        List<@Valid PlanFeatureRequest> features
) {
}
