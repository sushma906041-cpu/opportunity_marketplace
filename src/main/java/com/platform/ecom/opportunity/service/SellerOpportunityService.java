package com.platform.ecom.opportunity.service;

import com.platform.ecom.auth.entity.Role;
import com.platform.ecom.auth.entity.User;
import com.platform.ecom.auth.repository.UserRepository;
import com.platform.ecom.category.entity.Category;
import com.platform.ecom.category.entity.CategoryStatus;
import com.platform.ecom.category.repository.CategoryRepository;
import com.platform.ecom.opportunity.dto.seller.OpportunityRequestDto;
import com.platform.ecom.opportunity.dto.seller.OpportunityResponseDto;
import com.platform.ecom.opportunity.dto.seller.OpportunityUpdateDto;
import com.platform.ecom.opportunity.entity.Opportunity;
import com.platform.ecom.opportunity.entity.OpportunityStatus;
import com.platform.ecom.opportunity.entity.PublicationMode;
import com.platform.ecom.opportunity.repository.OpportunityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional
public class SellerOpportunityService {

    private final OpportunityRepository opportunityRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    // CREATE OPPORTUNITY
    public OpportunityResponseDto createOpportunity(
            OpportunityRequestDto request,
            UserDetails userDetails
    ) {

        User seller = getAuthenticatedSeller(userDetails);

        Category category = getApprovedCategory(request.categoryId());

        Opportunity opportunity = new Opportunity();

        opportunity.setSeller(seller);
        opportunity.setCategory(category);

        opportunity.setTitle(request.title().trim());
        opportunity.setSlug(generateUniqueSlug(request.title()));

        opportunity.setShortDescription(request.shortDescription());
        opportunity.setDetailedDescription(request.detailedDescription());
        opportunity.setOpportunityType(request.opportunityType());
        opportunity.setTechnologyInformation(request.technologyInformation());
        opportunity.setCountry(request.country());
        opportunity.setTerritory(request.territory());
        opportunity.setIndustry(request.industry());
        opportunity.setProjectDescription(request.projectDescription());
        opportunity.setCommercialStructure(request.commercialStructure());

        opportunity.setIndicativeValue(request.indicativeValue());
        opportunity.setCurrency(request.currency());

        opportunity.setPublicationMode(request.publicationMode());

        // New opportunities always begin as drafts.
        opportunity.setStatus(OpportunityStatus.DRAFT);

        Opportunity saved = opportunityRepository.save(opportunity);

        return mapToResponse(saved);
    }

    // GET ALL OPPORTUNITIES CREATED BY THE SELLER
    @Transactional(readOnly = true)
    public Page<OpportunityResponseDto> getMyOpportunities(
            UserDetails userDetails,
            Pageable pageable
    ) {

        User seller = getAuthenticatedSeller(userDetails);

        return opportunityRepository
                .findAllBySeller_IdOrderByCreatedAtDesc(
                        seller.getId(),
                        pageable
                )
                .map(this::mapToResponse);
    }

    // GET A SINGLE OPPORTUNITY OWNED BY THE SELLER
    @Transactional(readOnly = true)
    public OpportunityResponseDto getMyOpportunity(
            Long opportunityId,
            UserDetails userDetails
    ) {

        User seller = getAuthenticatedSeller(userDetails);

        Opportunity opportunity = getOwnedOpportunity(
                opportunityId,
                seller.getId()
        );

        return mapToResponse(opportunity);
    }

    // UPDATE OPPORTUNITY
    public OpportunityResponseDto updateOpportunity(
            Long opportunityId,
            OpportunityUpdateDto request,
            UserDetails userDetails
    ) {

        User seller = getAuthenticatedSeller(userDetails);

        Opportunity opportunity = getOwnedOpportunity(
                opportunityId,
                seller.getId()
        );

        // Only draft or rejected opportunities can be updated.
        if (opportunity.getStatus() != OpportunityStatus.DRAFT
                && opportunity.getStatus() != OpportunityStatus.REJECTED) {

            throw new IllegalStateException(
                    "Only draft or rejected opportunities can be updated."
            );
        }

        // Validate and get approved category.
        Category category = getApprovedCategory(request.categoryId());

        // Update slug if title changes.
        String newTitle = request.title().trim();

        if (!opportunity.getTitle().equals(newTitle)) {
            opportunity.setSlug(
                    generateUniqueSlug(newTitle, opportunity.getId())
            );
        }

        // Update only fields available in OpportunityUpdateDto.
        opportunity.setTitle(newTitle);
        opportunity.setCategory(category);
        opportunity.setShortDescription(request.shortDescription());

        // Clear previous rejection information after seller edits.
        opportunity.setRejectionReason(null);
        opportunity.setReviewedBy(null);
        opportunity.setReviewedAt(null);

        Opportunity saved = opportunityRepository.save(opportunity);

        return mapToResponse(saved);
    }

    // SUBMIT OPPORTUNITY FOR ADMIN APPROVAL
    public OpportunityResponseDto submitForApproval(
            Long opportunityId,
            UserDetails userDetails
    ) {

        User seller = getAuthenticatedSeller(userDetails);

        Opportunity opportunity = getOwnedOpportunity(
                opportunityId,
                seller.getId()
        );

        if (opportunity.getStatus() != OpportunityStatus.DRAFT
                && opportunity.getStatus() != OpportunityStatus.REJECTED) {
            throw new IllegalStateException(
                    "Only draft or rejected opportunities can be submitted."
            );
        }

        opportunity.setPublicationMode(PublicationMode.ADMIN_APPROVAL);
        opportunity.setStatus(OpportunityStatus.PENDING_APPROVAL);
        opportunity.setRejectionReason(null);

        return mapToResponse(
                opportunityRepository.save(opportunity)
        );
    }

    // DIRECT PUBLISH
    public OpportunityResponseDto publishDirectly(
            Long opportunityId,
            UserDetails userDetails
    ) {

        User seller = getAuthenticatedSeller(userDetails);

        Opportunity opportunity = getOwnedOpportunity(
                opportunityId,
                seller.getId()
        );

        if (opportunity.getStatus() != OpportunityStatus.DRAFT
                && opportunity.getStatus() != OpportunityStatus.REJECTED) {
            throw new IllegalStateException(
                    "Only draft or rejected opportunities can be published."
            );
        }

        opportunity.setPublicationMode(PublicationMode.DIRECT);
        opportunity.setStatus(OpportunityStatus.PUBLISHED);
        opportunity.setPublishedAt(java.time.LocalDateTime.now());

        opportunity.setReviewedBy(null);
        opportunity.setReviewedAt(null);
        opportunity.setRejectionReason(null);

        return mapToResponse(
                opportunityRepository.save(opportunity)
        );
    }

    // CLOSE OWN OPPORTUNITY
    public OpportunityResponseDto closeOpportunity(
            Long opportunityId,
            UserDetails userDetails
    ) {

        User seller = getAuthenticatedSeller(userDetails);

        Opportunity opportunity = getOwnedOpportunity(
                opportunityId,
                seller.getId()
        );

        if (opportunity.getStatus() != OpportunityStatus.PUBLISHED) {
            throw new IllegalStateException(
                    "Only published opportunities can be closed."
            );
        }

        opportunity.setStatus(OpportunityStatus.CLOSED);

        return mapToResponse(
                opportunityRepository.save(opportunity)
        );
    }

    // AUTHENTICATED SELLER
    private User getAuthenticatedSeller(UserDetails userDetails) {

        if (userDetails == null) {
            throw new AccessDeniedException("Authentication required.");
        }

        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() ->
                        new IllegalStateException("Authenticated user not found.")
                );

        if (!user.isEnabled()) {
            throw new AccessDeniedException("Your account is disabled.");
        }

        if (user.getRole() != Role.SELLER) {
            throw new AccessDeniedException(
                    "Only sellers can manage opportunities."
            );
        }

        return user;
    }

    // APPROVED CATEGORY
    private Category getApprovedCategory(Long categoryId) {

        return categoryRepository.findByIdAndStatus(
                        categoryId,
                        CategoryStatus.APPROVED
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Approved category not found."
                        )
                );
    }

    // OWNERSHIP CHECK
    private Opportunity getOwnedOpportunity(
            Long opportunityId,
            Long sellerId
    ) {

        return opportunityRepository.findByIdAndSeller_Id(
                        opportunityId,
                        sellerId
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Opportunity not found."
                        )
                );
    }

    // GENERATE UNIQUE SLUG
    private String generateUniqueSlug(String title) {

        String baseSlug = createSlug(title);
        String slug = baseSlug;

        int counter = 1;

        while (opportunityRepository.existsBySlug(slug)) {
            slug = baseSlug + "-" + counter++;
        }

        return slug;
    }

    private String generateUniqueSlug(
            String title,
            Long opportunityId
    ) {

        String baseSlug = createSlug(title);
        String slug = baseSlug;

        int counter = 1;

        while (opportunityRepository.existsBySlugAndIdNot(
                slug,
                opportunityId
        )) {
            slug = baseSlug + "-" + counter++;
        }

        return slug;
    }

    private String createSlug(String title) {

        String normalized = Normalizer.normalize(
                title.toLowerCase(Locale.ROOT),
                Normalizer.Form.NFD
        );

        String slug = normalized
                .replaceAll("\\p{M}", "")
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");

        return slug.isBlank() ? "opportunity" : slug;
    }

    // ENTITY TO RESPONSE DTO
    private OpportunityResponseDto mapToResponse(
            Opportunity opportunity
    ) {

        return new OpportunityResponseDto(
                opportunity.getId(),
                opportunity.getSeller().getId(),
                opportunity.getCategory().getId(),
                opportunity.getCategory().getName(),
                opportunity.getTitle(),
                opportunity.getSlug(),
                opportunity.getShortDescription(),
                opportunity.getDetailedDescription(),
                opportunity.getOpportunityType(),
                opportunity.getTechnologyInformation(),
                opportunity.getCountry(),
                opportunity.getTerritory(),
                opportunity.getIndustry(),
                opportunity.getProjectDescription(),
                opportunity.getCommercialStructure(),
                opportunity.getIndicativeValue(),
                opportunity.getCurrency(),
                opportunity.getStatus(),
                opportunity.getPublicationMode(),
                opportunity.getReviewedBy() != null
                        ? opportunity.getReviewedBy().getId()
                        : null,
                opportunity.getReviewedAt(),
                opportunity.getRejectionReason(),
                opportunity.getSuspensionReason(),
                opportunity.getPublishedAt(),
                opportunity.getCreatedAt(),
                opportunity.getUpdatedAt()
        );
    }
}
