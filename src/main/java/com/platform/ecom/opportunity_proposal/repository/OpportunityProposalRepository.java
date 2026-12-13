package com.platform.ecom.opportunity_proposal.repository;

import com.platform.ecom.opportunity_proposal.entity.OpportunityProposal;
import com.platform.ecom.opportunity_proposal.entity.ProposalStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OpportunityProposalRepository
        extends JpaRepository<OpportunityProposal, Long> {

    // A user's proposals on a website
    @EntityGraph(attributePaths = {"opportunity", "submittedBy"})
    List<OpportunityProposal>
    findAllByWebsite_IdAndSubmittedBy_IdOrderByCreatedAtDesc(
            Long websiteId,
            Long userId
    );

    // Find one proposal belonging to its submitter
    @EntityGraph(attributePaths = {"opportunity", "submittedBy"})
    Optional<OpportunityProposal>
    findByIdAndWebsite_IdAndSubmittedBy_Id(
            Long proposalId,
            Long websiteId,
            Long userId
    );

    // Website management: all proposals for an opportunity
    @EntityGraph(attributePaths = {"opportunity", "submittedBy"})
    List<OpportunityProposal>
    findAllByWebsite_IdAndOpportunity_IdOrderByCreatedAtDesc(
            Long websiteId,
            Long opportunityId
    );

    // Website management: proposals by status
    @EntityGraph(attributePaths = {"opportunity", "submittedBy"})
    List<OpportunityProposal>
    findAllByWebsite_IdAndStatusOrderByCreatedAtDesc(
            Long websiteId,
            ProposalStatus status
    );

    // Find a proposal within the current website
    @EntityGraph(attributePaths = {"opportunity", "submittedBy"})
    Optional<OpportunityProposal> findByIdAndWebsite_Id(
            Long proposalId,
            Long websiteId
    );

    boolean existsByWebsite_IdAndOpportunity_IdAndSubmittedBy_Id(
            Long websiteId,
            Long opportunityId,
            Long userId
    );

    long countByWebsite_IdAndOpportunity_Id(
            Long websiteId,
            Long opportunityId
    );

    long countByWebsite_IdAndSubmittedBy_Id(
            Long websiteId,
            Long userId
    );
}
