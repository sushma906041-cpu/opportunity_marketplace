package com.platform.ecom.subscription.dto;

import com.platform.ecom.subscription.entity.SubscriptionStatus;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record UpdateSubscriptionRequest(

        @NotNull
        SubscriptionStatus status,

        LocalDateTime endDate,

        Boolean autoRenew
) {
}
