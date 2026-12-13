package com.platform.ecom.opportunity.dto.request;

import jakarta.validation.constraints.Size;

public record ReviewOpportunityRequest(
        @Size(max = 1000,
                message = "Rejection reason cannot exceed 1000 characters")
        String rejectionReason

) {
}
