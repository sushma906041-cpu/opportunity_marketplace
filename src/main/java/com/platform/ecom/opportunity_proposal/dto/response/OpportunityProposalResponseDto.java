package com.platform.ecom.opportunity_proposal.dto.response;

import com.platform.ecom.opportunity_proposal.entity.ProposalStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OpportunityProposalResponseDto(

        Long id,

        Long websiteId,

        Long opportunityId,

        String opportunityTitle,

        Long submittedById,

        String submitterName,

        String title,

        String coverMessage,

        String proposedSolution,

        String approach,

        String deliverables,

        String timeline,

        BigDecimal proposedBudget,

        String currency,

        ProposalStatus status,

        Long reviewedById,

        LocalDateTime reviewedAt,

        String responseMessage,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {
}
