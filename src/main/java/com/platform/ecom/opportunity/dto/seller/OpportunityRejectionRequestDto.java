package com.platform.ecom.opportunity.dto.seller;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OpportunityRejectionRequestDto(

        @NotBlank(message = "Rejection reason is required")
        @Size(max = 1000)
        String rejectionReason

) {}
