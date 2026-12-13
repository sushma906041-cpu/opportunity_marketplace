package com.platform.ecom.opportunity_proposal.service;

import com.platform.ecom.auth.entity.User;
import com.platform.ecom.auth.repository.UserRepository;
import com.platform.ecom.auth.service.permission.WebsitePermissionService;
import com.platform.ecom.opportunity.entity.Opportunity;
import com.platform.ecom.opportunity.entity.OpportunityStatus;
import com.platform.ecom.opportunity.repository.OpportunityRepository;
import com.platform.ecom.opportunity_proposal.dto.request.CreateProposalRequest;
import com.platform.ecom.opportunity_proposal.dto.request.ReviewProposalRequest;
import com.platform.ecom.opportunity_proposal.dto.request.UpdateProposalRequest;
import com.platform.ecom.opportunity_proposal.dto.response.OpportunityProposalResponseDto;
import com.platform.ecom.opportunity_proposal.entity.OpportunityProposal;
import com.platform.ecom.opportunity_proposal.entity.ProposalStatus;
import com.platform.ecom.opportunity_proposal.repository.OpportunityProposalRepository;
import com.platform.ecom.website.website.access.WebsiteUserIdentity;
import com.platform.ecom.website.website.entity.Website;
import com.platform.ecom.website.website.repository.WebsiteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class OpportunityProposalService {

    private final OpportunityProposalRepository proposalRepository;
    private final OpportunityRepository opportunityRepository;
    private final UserRepository userRepository;
    private final WebsiteRepository websiteRepository;
    private final WebsitePermissionService websitePermissionService;

    // CREATE PROPOSAL

    public OpportunityProposalResponseDto createProposal(
            Long websiteId,
            Long opportunityId,
            Authentication authentication,
            CreateProposalRequest request
    ) {
        Long userId = getUserId(authentication);

        requirePermission(
                websiteId,
                authentication,
                "proposal.create"
        );

        Opportunity opportunity = opportunityRepository
                .findByIdAndWebsite_IdAndStatus(
                        opportunityId,
                        websiteId,
                        OpportunityStatus.PUBLISHED
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Published opportunity not found"
                ));

        if (proposalRepository
                .existsByWebsite_IdAndOpportunity_IdAndSubmittedBy_Id(
                        websiteId,
                        opportunityId,
                        userId
                )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You have already submitted a proposal for this opportunity"
            );
        }

        Website website = websiteRepository.findById(websiteId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Website not found"
                ));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        OpportunityProposal proposal = new OpportunityProposal();

        proposal.setWebsite(website);
        proposal.setOpportunity(opportunity);
        proposal.setSubmittedBy(user);

        proposal.setTitle(request.title());
        proposal.setCoverMessage(request.coverMessage());
        proposal.setProposedSolution(request.proposedSolution());
        proposal.setApproach(request.approach());
        proposal.setDeliverables(request.deliverables());
        proposal.setTimeline(request.timeline());
        proposal.setProposedBudget(request.proposedBudget());
        proposal.setCurrency(request.currency());

        proposal.setStatus(ProposalStatus.SUBMITTED);

        return mapResponse(proposalRepository.save(proposal));
    }

    // GET MY PROPOSALS

    @Transactional(readOnly = true)
    public List<OpportunityProposalResponseDto> getMyProposals(
            Long websiteId,
            Authentication authentication
    ) {
        Long userId = getUserId(authentication);

        requirePermission(
                websiteId,
                authentication,
                "proposal.view_own"
        );

        return proposalRepository
                .findAllByWebsite_IdAndSubmittedBy_IdOrderByCreatedAtDesc(
                        websiteId,
                        userId
                )
                .stream()
                .map(this::mapResponse)
                .toList();
    }

    // GET ONE PROPOSAL

    @Transactional(readOnly = true)
    public OpportunityProposalResponseDto getProposal(
            Long websiteId,
            Long proposalId,
            Authentication authentication
    ) {
        Long userId = getUserId(authentication);

        boolean ownProposal = websitePermissionService.hasPermission(
                websiteId,
                authentication,
                "proposal.view_own"
        );

        boolean canViewAll = websitePermissionService.hasPermission(
                websiteId,
                authentication,
                "proposal.view"
        );

        if (!ownProposal && !canViewAll) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Missing proposal viewing permission"
            );
        }

        OpportunityProposal proposal;

        if (canViewAll) {
            proposal = proposalRepository
                    .findByIdAndWebsite_Id(proposalId, websiteId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Proposal not found"
                    ));
        } else {
            proposal = proposalRepository
                    .findByIdAndWebsite_IdAndSubmittedBy_Id(
                            proposalId,
                            websiteId,
                            userId
                    )
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Proposal not found"
                    ));
        }

        return mapResponse(proposal);
    }

    // GET PROPOSALS FOR AN OPPORTUNITY

    @Transactional(readOnly = true)
    public List<OpportunityProposalResponseDto> getOpportunityProposals(
            Long websiteId,
            Long opportunityId,
            Authentication authentication
    ) {
        requirePermission(
                websiteId,
                authentication,
                "proposal.view"
        );

        opportunityRepository
                .findByIdAndWebsite_Id(opportunityId, websiteId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Opportunity not found"
                ));

        return proposalRepository
                .findAllByWebsite_IdAndOpportunity_IdOrderByCreatedAtDesc(
                        websiteId,
                        opportunityId
                )
                .stream()
                .map(this::mapResponse)
                .toList();
    }

    // UPDATE OWN PROPOSAL

    public OpportunityProposalResponseDto updateProposal(
            Long websiteId,
            Long proposalId,
            Authentication authentication,
            UpdateProposalRequest request
    ) {
        Long userId = getUserId(authentication);

        requirePermission(
                websiteId,
                authentication,
                "proposal.update_own"
        );

        OpportunityProposal proposal = getOwnProposal(
                websiteId, proposalId, userId
        );

        if (proposal.getStatus() != ProposalStatus.SUBMITTED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only submitted proposals can be edited"
            );
        }

        proposal.setTitle(request.title());
        proposal.setCoverMessage(request.coverMessage());
        proposal.setProposedSolution(request.proposedSolution());
        proposal.setApproach(request.approach());
        proposal.setDeliverables(request.deliverables());
        proposal.setTimeline(request.timeline());
        proposal.setProposedBudget(request.proposedBudget());
        proposal.setCurrency(request.currency());

        return mapResponse(proposalRepository.save(proposal));
    }

    // WITHDRAW OWN PROPOSAL

    public OpportunityProposalResponseDto withdrawProposal(
            Long websiteId,
            Long proposalId,
            Authentication authentication
    ) {
        Long userId = getUserId(authentication);

        requirePermission(
                websiteId,
                authentication,
                "proposal.withdraw_own"
        );

        OpportunityProposal proposal = getOwnProposal(
                websiteId, proposalId, userId
        );

        if (proposal.getStatus() != ProposalStatus.SUBMITTED
                && proposal.getStatus() != ProposalStatus.UNDER_REVIEW) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This proposal cannot be withdrawn"
            );
        }

        proposal.setStatus(ProposalStatus.WITHDRAWN);

        return mapResponse(proposalRepository.save(proposal));
    }

    // REVIEW PROPOSAL

    public OpportunityProposalResponseDto reviewProposal(
            Long websiteId,
            Long proposalId,
            Authentication authentication,
            ReviewProposalRequest request
    ) {
        Long reviewerId = getUserId(authentication);

        requirePermission(
                websiteId,
                authentication,
                "proposal.review"
        );

        OpportunityProposal proposal = proposalRepository
                .findByIdAndWebsite_Id(proposalId, websiteId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Proposal not found"
                ));

        if (proposal.getStatus() == ProposalStatus.WITHDRAWN
                || proposal.getStatus() == ProposalStatus.ACCEPTED
                || proposal.getStatus() == ProposalStatus.REJECTED) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This proposal can no longer be reviewed"
            );
        }

        ProposalStatus newStatus = request.status();

        if (newStatus != ProposalStatus.UNDER_REVIEW
                && newStatus != ProposalStatus.ACCEPTED
                && newStatus != ProposalStatus.REJECTED) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid review status"
            );
        }

        User reviewer = userRepository.findById(reviewerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Reviewer not found"
                ));

        proposal.setStatus(newStatus);
        proposal.setReviewedBy(reviewer);
        proposal.setReviewedAt(LocalDateTime.now());
        proposal.setResponseMessage(request.responseMessage());

        return mapResponse(proposalRepository.save(proposal));
    }

    // HELPERS

    private OpportunityProposal getOwnProposal(
            Long websiteId,
            Long proposalId,
            Long userId
    ) {
        return proposalRepository
                .findByIdAndWebsite_IdAndSubmittedBy_Id(
                        proposalId,
                        websiteId,
                        userId
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Proposal not found"
                ));
    }

    private Long getUserId(Authentication authentication) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal()
                instanceof WebsiteUserIdentity identity)
                || identity.getUserId() == null) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authenticated website user required"
            );
        }

        return identity.getUserId();
    }

    private void requirePermission(
            Long websiteId,
            Authentication authentication,
            String permission
    ) {
        if (!websitePermissionService.hasPermission(
                websiteId, authentication, permission
        )) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Missing permission: " + permission
            );
        }
    }

    private OpportunityProposalResponseDto mapResponse(
            OpportunityProposal proposal
    ) {
        return new OpportunityProposalResponseDto(
                proposal.getId(),
                proposal.getWebsite().getId(),
                proposal.getOpportunity().getId(),
                proposal.getOpportunity().getTitle(),
                proposal.getSubmittedBy().getId(),
                proposal.getSubmittedBy().getName(),
                proposal.getTitle(),
                proposal.getCoverMessage(),
                proposal.getProposedSolution(),
                proposal.getApproach(),
                proposal.getDeliverables(),
                proposal.getTimeline(),
                proposal.getProposedBudget(),
                proposal.getCurrency(),
                proposal.getStatus(),
                proposal.getReviewedBy() != null
                        ? proposal.getReviewedBy().getId()
                        : null,
                proposal.getReviewedAt(),
                proposal.getResponseMessage(),
                proposal.getCreatedAt(),
                proposal.getUpdatedAt()
        );
    }
}
