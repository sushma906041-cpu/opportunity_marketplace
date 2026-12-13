package com.platform.ecom.opportunity_proposal.controller;

import com.platform.ecom.opportunity_proposal.dto.request.CreateProposalRequest;
import com.platform.ecom.opportunity_proposal.dto.request.ReviewProposalRequest;
import com.platform.ecom.opportunity_proposal.dto.request.UpdateProposalRequest;
import com.platform.ecom.opportunity_proposal.dto.response.OpportunityProposalResponseDto;
import com.platform.ecom.opportunity_proposal.service.OpportunityProposalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class OpportunityProposalController {

    private final OpportunityProposalService proposalService;

    public OpportunityProposalController(OpportunityProposalService proposalService) {
        this.proposalService = proposalService;
    }

    // Submit proposal against an opportunity
    @PostMapping("/opportunities/{opportunityId}/proposals")
    @ResponseStatus(HttpStatus.CREATED)
    public OpportunityProposalResponseDto createProposal(
            @RequestAttribute("WEBSITE_ID") Long websiteId,
            @PathVariable Long opportunityId,
            Authentication authentication,
            @Valid @RequestBody CreateProposalRequest request
    ) {
        return proposalService.createProposal(
                websiteId,
                opportunityId,
                authentication,
                request
        );
    }

    // Get current user's proposals
    @GetMapping("/proposals/my")
    public List<OpportunityProposalResponseDto> getMyProposals(
            @RequestAttribute("WEBSITE_ID") Long websiteId,
            Authentication authentication
    ) {
        return proposalService.getMyProposals(
                websiteId, authentication
        );
    }

    // Get one proposal
    @GetMapping("/proposals/{proposalId}")
    public OpportunityProposalResponseDto getProposal(
            @RequestAttribute("WEBSITE_ID") Long websiteId,
            @PathVariable Long proposalId,
            Authentication authentication
    ) {
        return proposalService.getProposal(
                websiteId, proposalId, authentication
        );
    }

    // Website management: get proposals for one opportunity
    @GetMapping("/opportunities/{opportunityId}/proposals")
    public List<OpportunityProposalResponseDto> getOpportunityProposals(
            @RequestAttribute("WEBSITE_ID") Long websiteId,
            @PathVariable Long opportunityId,
            Authentication authentication
    ) {
        return proposalService.getOpportunityProposals(
                websiteId,
                opportunityId,
                authentication
        );
    }

    // Edit own proposal
    @PutMapping("/proposals/{proposalId}")
    public OpportunityProposalResponseDto updateProposal(
            @RequestAttribute("WEBSITE_ID") Long websiteId,
            @PathVariable Long proposalId,
            Authentication authentication,
            @Valid @RequestBody UpdateProposalRequest request
    ) {
        return proposalService.updateProposal(
                websiteId,
                proposalId,
                authentication,
                request
        );
    }

    // Withdraw own proposal
    @PatchMapping("/proposals/{proposalId}/withdraw")
    public OpportunityProposalResponseDto withdrawProposal(
            @RequestAttribute("WEBSITE_ID") Long websiteId,
            @PathVariable Long proposalId,
            Authentication authentication
    ) {
        return proposalService.withdrawProposal(
                websiteId, proposalId, authentication
        );
    }

    // Website management: review proposal
    @PatchMapping("/proposals/{proposalId}/review")
    public OpportunityProposalResponseDto reviewProposal(
            @RequestAttribute("WEBSITE_ID") Long websiteId,
            @PathVariable Long proposalId,
            Authentication authentication,
            @Valid @RequestBody ReviewProposalRequest request
    ) {
        return proposalService.reviewProposal(
                websiteId,
                proposalId,
                authentication,
                request
        );
    }
}
