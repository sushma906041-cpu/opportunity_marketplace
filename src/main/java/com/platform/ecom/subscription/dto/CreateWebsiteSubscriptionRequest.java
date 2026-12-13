package com.platform.ecom.subscription.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateWebsiteSubscriptionRequest (

        @NotNull
        Long websiteId,

        @NotNull
        Long planId,

        @NotNull
        LocalDateTime startDate,

        LocalDateTime endDate,

        Boolean autoRenew

) {
}
