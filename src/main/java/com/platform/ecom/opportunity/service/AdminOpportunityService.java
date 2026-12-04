package com.platform.ecom.opportunity.service;

import com.platform.ecom.auth.entity.Role;
import com.platform.ecom.auth.entity.User;
import com.platform.ecom.auth.repository.UserRepository;
import com.platform.ecom.category.entity.Category;
import com.platform.ecom.opportunity.dto.seller.OpportunityRejectionRequestDto;
import com.platform.ecom.opportunity.dto.seller.OpportunityResponseDto;
import com.platform.ecom.opportunity.dto.seller.OpportunitySuspensionRequestDto;
import com.platform.ecom.opportunity.entity.Opportunity;
import com.platform.ecom.opportunity.entity.OpportunityStatus;
import com.platform.ecom.opportunity.repository.OpportunityRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AdminOpportunityService {

    private final OpportunityRepository opportunityRepository;
    private final UserRepository userRepository;

    /*
     * Get all opportunities waiting for admin approval.
     */
    @Transactional(readOnly = true)
    public Page<OpportunityResponseDto> getPendingOpportunities(
            UserDetails userDetails,
            Pageable pageable
    ) {

        getAuthenticatedAdmin(userDetails);

        return opportunityRepository
                .findAllByStatusOrderByCreatedAtAsc(
                        OpportunityStatus.PENDING_APPROVAL,
                        pageable
                )
                .map(this::mapToResponse);
    }

    /*
     * Get any opportunity by ID for admin review.
     */
    @Transactional(readOnly = true)
    public OpportunityResponseDto getOpportunityForReview(
            Long opportunityId,
            UserDetails userDetails
    ) {

        getAuthenticatedAdmin(userDetails);

        Opportunity opportunity = getOpportunity(opportunityId);

        return mapToResponse(opportunity);
    }

    /*
     * Approve an opportunity submitted for admin approval.
     */
    @Transactional
    public OpportunityResponseDto approveOpportunity(
            Long opportunityId,
            UserDetails userDetails
    ) {

        User admin = getAuthenticatedAdmin(userDetails);

        Opportunity opportunity = getOpportunity(opportunityId);

        if (opportunity.getStatus() != OpportunityStatus.PENDING_APPROVAL) {
            throw new IllegalStateException(
                    "Only pending opportunities can be approved."
            );
        }

        opportunity.setStatus(OpportunityStatus.PUBLISHED);
        opportunity.setReviewedBy(admin);
        opportunity.setReviewedAt(LocalDateTime.now());
        opportunity.setRejectionReason(null);
        opportunity.setSuspensionReason(null);

        if (opportunity.getPublishedAt() == null) {
            opportunity.setPublishedAt(LocalDateTime.now());
        }

        Opportunity saved = opportunityRepository.save(opportunity);

        return mapToResponse(saved);
    }

    /*
     * Reject an opportunity submitted for admin approval.
     */
    @Transactional
    public OpportunityResponseDto rejectOpportunity(
            Long opportunityId,
            OpportunityRejectionRequestDto request,
            UserDetails userDetails
    ) {

        User admin = getAuthenticatedAdmin(userDetails);

        Opportunity opportunity = getOpportunity(opportunityId);

        if (opportunity.getStatus() != OpportunityStatus.PENDING_APPROVAL) {
            throw new IllegalStateException(
                    "Only pending opportunities can be rejected."
            );
        }

        if (request == null
                || request.rejectionReason() == null
                || request.rejectionReason().isBlank()) {

            throw new IllegalArgumentException(
                    "Rejection reason is required."
            );
        }

        opportunity.setStatus(OpportunityStatus.REJECTED);
        opportunity.setReviewedBy(admin);
        opportunity.setReviewedAt(LocalDateTime.now());
        opportunity.setRejectionReason(
                request.rejectionReason().trim()
        );

        Opportunity saved = opportunityRepository.save(opportunity);

        return mapToResponse(saved);
    }

    /*
     * Suspend an already published opportunity.
     */
    @Transactional
    public OpportunityResponseDto suspendOpportunity(
            Long opportunityId,
            OpportunitySuspensionRequestDto request,
            UserDetails userDetails
    ) {

        getAuthenticatedAdmin(userDetails);

        Opportunity opportunity = getOpportunity(opportunityId);

        if (opportunity.getStatus() != OpportunityStatus.PUBLISHED) {
            throw new IllegalStateException(
                    "Only published opportunities can be suspended."
            );
        }

        if (request == null
                || request.suspensionReason() == null
                || request.suspensionReason().isBlank()) {

            throw new IllegalArgumentException(
                    "Suspension reason is required."
            );
        }

        opportunity.setStatus(OpportunityStatus.SUSPENDED);
        opportunity.setSuspensionReason(
                request.suspensionReason().trim()
        );

        Opportunity saved = opportunityRepository.save(opportunity);

        return mapToResponse(saved);
    }

    /*
     * Restore a suspended opportunity.
     */
    @Transactional
    public OpportunityResponseDto restoreOpportunity(
            Long opportunityId,
            UserDetails userDetails
    ) {

        getAuthenticatedAdmin(userDetails);

        Opportunity opportunity = getOpportunity(opportunityId);

        if (opportunity.getStatus() != OpportunityStatus.SUSPENDED) {
            throw new IllegalStateException(
                    "Only suspended opportunities can be restored."
            );
        }

        opportunity.setStatus(OpportunityStatus.PUBLISHED);
        opportunity.setSuspensionReason(null);

        Opportunity saved = opportunityRepository.save(opportunity);

        return mapToResponse(saved);
    }

    /*
     * Authenticate and authorize admin users.
     */
    private User getAuthenticatedAdmin(UserDetails userDetails) {

        if (userDetails == null) {
            throw new AccessDeniedException(
                    "Authentication is required."
            );
        }

        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() ->
                        new AccessDeniedException("User account not found.")
                );

        if (!user.isEnabled()) {
            throw new AccessDeniedException(
                    "Your account is disabled."
            );
        }

        if (user.getRole() != Role.ADMIN
                && user.getRole() != Role.ADMIN_STAFF) {

            throw new AccessDeniedException(
                    "Only administrators can manage opportunities."
            );
        }

        return user;
    }

    /*
     * Find an opportunity.
     */
    private Opportunity getOpportunity(Long opportunityId) {

        return opportunityRepository.findById(opportunityId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Opportunity not found."
                        )
                );
    }

    /**
     * Convert Opportunity entity into response DTO.
     */
    private OpportunityResponseDto mapToResponse(
            Opportunity opportunity
    ) {

        Category category = opportunity.getCategory();

        return new OpportunityResponseDto(

                // Basic information
                opportunity.getId(),

                // Seller information
                opportunity.getSeller().getId(),

                // Category information
                category.getId(),
                category.getName(),

                // Opportunity details
                opportunity.getTitle(),
                opportunity.getSlug(),
                opportunity.getShortDescription(),
                opportunity.getDetailedDescription(),

                // Type and technology
                opportunity.getOpportunityType(),
                opportunity.getTechnologyInformation(),

                // Location and industry
                opportunity.getCountry(),
                opportunity.getTerritory(),
                opportunity.getIndustry(),

                // Project information
                opportunity.getProjectDescription(),
                opportunity.getCommercialStructure(),

                // Financial information
                opportunity.getIndicativeValue(),
                opportunity.getCurrency(),

                // Status and publication
                opportunity.getStatus(),
                opportunity.getPublicationMode(),

                // Review information
                opportunity.getReviewedBy() != null
                        ? opportunity.getReviewedBy().getId()
                        : null,

                opportunity.getReviewedAt(),
                opportunity.getRejectionReason(),
                opportunity.getSuspensionReason(),

                // Timestamps
                opportunity.getPublishedAt(),
                opportunity.getCreatedAt(),
                opportunity.getUpdatedAt()
        );
    }
}