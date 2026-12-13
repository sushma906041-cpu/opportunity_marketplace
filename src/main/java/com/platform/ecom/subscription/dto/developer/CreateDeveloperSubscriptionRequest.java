package com.platform.ecom.subscription.dto.developer;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateDeveloperSubscriptionRequest (

        @NotNull
        Long developerId,

        @NotNull
        Long planId,

        @NotNull
        LocalDateTime startDate,

        LocalDateTime endDate,

        Boolean autoRenew

) {}
