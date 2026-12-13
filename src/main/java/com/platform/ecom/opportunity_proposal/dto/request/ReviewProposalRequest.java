package com.platform.ecom.opportunity_proposal.dto.request;

import com.platform.ecom.opportunity_proposal.entity.ProposalStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReviewProposalRequest(

        @NotNull
        ProposalStatus status,

        @Size(max = 10000)
        String responseMessage
) {
}
