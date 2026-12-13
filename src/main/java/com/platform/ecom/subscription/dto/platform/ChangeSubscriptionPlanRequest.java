package com.platform.ecom.subscription.dto.platform;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record ChangeSubscriptionPlanRequest(
        @NotNull
        Long newPlanId,

        @NotNull
        LocalDateTime effectiveAt
) {
}
