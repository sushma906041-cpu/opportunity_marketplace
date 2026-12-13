package com.platform.ecom.opportunity_proposal.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record UpdateProposalRequest (
        @NotBlank
        @Size(max = 180)
        String title,

        @Size(max = 10000)
        String coverMessage,

        @NotBlank
        String proposedSolution,

        String approach,

        String deliverables,

        @Size(max = 150)
        String timeline,

        @DecimalMin(value = "0.0", inclusive = false)
        @Digits(integer = 17, fraction = 2)
        BigDecimal proposedBudget,

        @Pattern(regexp = "^[A-Z]{3}$")
        String currency


) {
}
