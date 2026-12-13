package com.platform.ecom.opportunity.service;

import com.platform.ecom.auth.entity.User;
import com.platform.ecom.auth.repository.UserRepository;
import com.platform.ecom.auth.service.permission.WebsitePermissionService;
import com.platform.ecom.category.entity.Category;
import com.platform.ecom.category.entity.CategoryStatus;
import com.platform.ecom.category.repository.CategoryRepository;
import com.platform.ecom.media.media.dto.response.MediaAttachmentResponseDto;
import com.platform.ecom.media.media.entity.MediaAttachment;
import com.platform.ecom.media.media.entity.MediaAttachmentType;
import com.platform.ecom.media.media.entity.MediaVisibility;
import com.platform.ecom.media.media.repository.MediaAttachmentRepository;
import com.platform.ecom.opportunity.dto.request.CreateOpportunityRequest;
import com.platform.ecom.opportunity.dto.request.ReviewOpportunityRequest;
import com.platform.ecom.opportunity.dto.request.UpdateOpportunityRequest;
import com.platform.ecom.opportunity.dto.response.OpportunityPublicResponseDto;
import com.platform.ecom.opportunity.dto.response.OpportunityResponseDto;
import com.platform.ecom.opportunity.entity.Opportunity;
import com.platform.ecom.opportunity.entity.OpportunityStatus;
import com.platform.ecom.opportunity.entity.PublicationMode;
import com.platform.ecom.opportunity.repository.OpportunityRepository;
import com.platform.ecom.website.website.access.WebsiteUserIdentity;
import com.platform.ecom.website.website.entity.Website;
import com.platform.ecom.website.website.repository.WebsiteRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional
public class OpportunityService {

    private final OpportunityRepository opportunityRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final WebsiteRepository websiteRepository;
    private final WebsitePermissionService websitePermissionService;
    private final MediaAttachmentRepository mediaAttachmentRepository;

    // CREATE OPPORTUNITY
    public OpportunityResponseDto createOpportunity(
            Long websiteId,
            CreateOpportunityRequest request,
            Authentication authentication
    ) {

        requirePermission(
                websiteId,
                authentication,
                "opportunity.create"
        );

        User creator = getCurrentUser(authentication);

        Website website = getWebsite(websiteId);

        Category category = getValidCategory(
                websiteId,
                request.categoryId()
        );

        String slug = generateSlug(request.title());

        if (opportunityRepository.existsByWebsite_IdAndSlug(
                websiteId,
                slug
        )) {
            throw new IllegalArgumentException(
                    "An opportunity with this title already exists"
            );
        }

        Opportunity opportunity = new Opportunity();

        opportunity.setWebsite(website);
        opportunity.setCreatedBy(creator);
        opportunity.setCategory(category);

        opportunity.setTitle(request.title().trim());
        opportunity.setSlug(slug);
        opportunity.setShortDescription(request.shortDescription());
        opportunity.setDetailedDescription(request.detailedDescription());
        opportunity.setOpportunityType(request.opportunityType());
        opportunity.setTechnologyInformation(
                request.technologyInformation()
        );
        opportunity.setCountry(request.country());
        opportunity.setTerritory(request.territory());
        opportunity.setIndustry(request.industry());
        opportunity.setProjectDescription(
                request.projectDescription()
        );
        opportunity.setCommercialStructure(
                request.commercialStructure()
        );
        opportunity.setIndicativeValue(request.indicativeValue());
        opportunity.setCurrency(request.currency());
        opportunity.setPublicationMode(request.publicationMode());

        if (request.publicationMode() == PublicationMode.DIRECT) {

            requirePermission(
                    websiteId,
                    authentication,
                    "opportunity.publish"
            );

            opportunity.setStatus(OpportunityStatus.PUBLISHED);
            opportunity.setPublishedAt(LocalDateTime.now());

        } else {

            opportunity.setStatus(
                    OpportunityStatus.PENDING_APPROVAL
            );
        }

        return mapToResponse(
                opportunityRepository.save(opportunity)
        );
    }

    // GET ALL WEBSITE OPPORTUNITIES
    @Transactional(readOnly = true)
    public List<OpportunityResponseDto> getOpportunities(
            Long websiteId,
            Authentication authentication
    ) {

        requirePermission(
                websiteId,
                authentication,
                "opportunity.view"
        );

        return opportunityRepository
                .findAllByWebsite_IdAndStatusOrderByCreatedAtAsc(
                        websiteId,
                        OpportunityStatus.PUBLISHED
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET MY OPPORTUNITIES
    @Transactional(readOnly = true)
    public List<OpportunityResponseDto> getMyOpportunities(
            Long websiteId,
            Authentication authentication
    ) {

        requirePermission(
                websiteId,
                authentication,
                "opportunity.view"
        );

        Long userId = getUserId(authentication);

        return opportunityRepository
                .findAllByWebsite_IdAndCreatedBy_IdOrderByCreatedAtDesc(
                        websiteId,
                        userId,
                        org.springframework.data.domain.Pageable.unpaged()
                )
                .getContent()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET OPPORTUNITY BY ID
    @Transactional(readOnly = true)
    public OpportunityResponseDto getOpportunity(
            Long websiteId,
            Long opportunityId,
            Authentication authentication
    ) {

        requirePermission(
                websiteId,
                authentication,
                "opportunity.view"
        );

        return mapToResponse(
                findOpportunity(websiteId, opportunityId)
        );
    }

    // UPDATE OPPORTUNITY
    public OpportunityResponseDto updateOpportunity(
            Long websiteId,
            Long opportunityId,
            UpdateOpportunityRequest request,
            Authentication authentication
    ) {

        Opportunity opportunity = findOpportunity(
                websiteId,
                opportunityId
        );

        authorizeUpdate(
                websiteId,
                opportunity,
                authentication
        );

        if (opportunity.getStatus() == OpportunityStatus.CLOSED
                || opportunity.getStatus() == OpportunityStatus.SUSPENDED
                || opportunity.getStatus() == OpportunityStatus.PUBLISHED) {
            throw new IllegalStateException(
                    "This opportunity cannot be edited in its current status"
            );
        }

        Category category = getValidCategory(
                websiteId,
                request.categoryId()
        );

        String newSlug = generateSlug(request.title());

        if (!opportunity.getSlug().equals(newSlug)
                && opportunityRepository
                .existsByWebsite_IdAndSlugAndIdNot(
                        websiteId,
                        newSlug,
                        opportunityId
                )) {

            throw new IllegalArgumentException(
                    "Another opportunity already uses this title"
            );
        }

        opportunity.setCategory(category);
        opportunity.setTitle(request.title().trim());
        opportunity.setSlug(newSlug);
        opportunity.setShortDescription(request.shortDescription());
        opportunity.setDetailedDescription(request.detailedDescription());
        opportunity.setOpportunityType(request.opportunityType());
        opportunity.setTechnologyInformation(
                request.technologyInformation()
        );
        opportunity.setCountry(request.country());
        opportunity.setTerritory(request.territory());
        opportunity.setIndustry(request.industry());
        opportunity.setProjectDescription(
                request.projectDescription()
        );
        opportunity.setCommercialStructure(
                request.commercialStructure()
        );
        opportunity.setIndicativeValue(request.indicativeValue());
        opportunity.setCurrency(request.currency());

        return mapToResponse(
                opportunityRepository.save(opportunity)
        );
    }

    // PUBLISH OPPORTUNITY
    public OpportunityResponseDto publishOpportunity(
            Long websiteId,
            Long opportunityId,
            Authentication authentication
    ) {

        requirePermission(
                websiteId,
                authentication,
                "opportunity.publish"
        );

        Opportunity opportunity = findOpportunity(
                websiteId,
                opportunityId
        );

        if (opportunity.getStatus() != OpportunityStatus.DRAFT
                && opportunity.getStatus() != OpportunityStatus.REJECTED) {
            throw new IllegalStateException(
                    "Only draft or rejected opportunities can be published directly"
            );
        }

        opportunity.setStatus(OpportunityStatus.PUBLISHED);
        opportunity.setPublishedAt(LocalDateTime.now());
        opportunity.setReviewedBy(null);
        opportunity.setReviewedAt(null);
        opportunity.setRejectionReason(null);

        return mapToResponse(
                opportunityRepository.save(opportunity)
        );
    }

    // APPROVE OPPORTUNITY
    public OpportunityResponseDto approveOpportunity(
            Long websiteId,
            Long opportunityId,
            Authentication authentication
    ) {

        requirePermission(
                websiteId,
                authentication,
                "opportunity.review"
        );

        Opportunity opportunity = findOpportunity(
                websiteId,
                opportunityId
        );

        if (opportunity.getStatus()
                != OpportunityStatus.PENDING_APPROVAL) {

            throw new IllegalStateException(
                    "Only pending opportunities can be approved"
            );
        }

        opportunity.setStatus(OpportunityStatus.PUBLISHED);
        opportunity.setReviewedBy(getCurrentUser(authentication));
        opportunity.setReviewedAt(LocalDateTime.now());
        opportunity.setPublishedAt(LocalDateTime.now());
        opportunity.setRejectionReason(null);

        return mapToResponse(
                opportunityRepository.save(opportunity)
        );
    }

    // REJECT OPPORTUNITY
    public OpportunityResponseDto rejectOpportunity(
            Long websiteId,
            Long opportunityId,
            ReviewOpportunityRequest request,
            Authentication authentication
    ) {

        requirePermission(
                websiteId,
                authentication,
                "opportunity.review"
        );

        if (request.rejectionReason() == null
                || request.rejectionReason().isBlank()) {

            throw new IllegalArgumentException(
                    "Rejection reason is required"
            );
        }

        Opportunity opportunity = findOpportunity(
                websiteId,
                opportunityId
        );

        if (opportunity.getStatus()
                != OpportunityStatus.PENDING_APPROVAL) {

            throw new IllegalStateException(
                    "Only pending opportunities can be rejected"
            );
        }

        opportunity.setStatus(OpportunityStatus.REJECTED);
        opportunity.setReviewedBy(getCurrentUser(authentication));
        opportunity.setReviewedAt(LocalDateTime.now());
        opportunity.setRejectionReason(
                request.rejectionReason().trim()
        );

        return mapToResponse(
                opportunityRepository.save(opportunity)
        );
    }

    // CLOSE OPPORTUNITY
    public OpportunityResponseDto closeOpportunity(
            Long websiteId,
            Long opportunityId,
            Authentication authentication
    ) {

        Opportunity opportunity = findOpportunity(
                websiteId,
                opportunityId
        );

        authorizeDelete(
                websiteId,
                opportunity,
                authentication
        );

        opportunity.setStatus(OpportunityStatus.CLOSED);

        return mapToResponse(
                opportunityRepository.save(opportunity)
        );
    }

    // PUBLIC PUBLISHED OPPORTUNITIES
    @Transactional(readOnly = true)
    public List<OpportunityPublicResponseDto> getPublicOpportunities(
            Long websiteId
    ) {

        return opportunityRepository
                .findAllByWebsite_IdAndStatusOrderByPublishedAtDesc(
                        websiteId,
                        OpportunityStatus.PUBLISHED,
                        org.springframework.data.domain.Pageable.unpaged()
                )
                .getContent()
                .stream()
                .map(this::mapToPublicResponse)
                .toList();
    }

    // PUBLIC OPPORTUNITY BY SLUG
    @Transactional(readOnly = true)
    public OpportunityPublicResponseDto getPublicOpportunity(
            Long websiteId,
            String slug
    ) {

        Opportunity opportunity = opportunityRepository
                .findByWebsite_IdAndSlugAndStatus(
                        websiteId,
                        slug,
                        OpportunityStatus.PUBLISHED
                )
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Published opportunity not found"
                        )
                );

        return mapToPublicResponse(opportunity);
    }

    // FIND OPPORTUNITY WITH TENANT CHECK
    private Opportunity findOpportunity(
            Long websiteId,
            Long opportunityId
    ) {

        return opportunityRepository
                .findByIdAndWebsite_Id(opportunityId, websiteId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Opportunity not found in this website"
                        )
                );
    }

    // GET CATEGORY ONLY IF APPROVED AND BELONGING TO WEBSITE
    private Category getValidCategory(
            Long websiteId,
            Long categoryId
    ) {

        return categoryRepository
                .findByIdAndWebsite_IdAndStatus(
                        categoryId,
                        websiteId,
                        CategoryStatus.APPROVED
                )
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Approved category not found in this website"
                        )
                );
    }

    // UPDATE AUTHORIZATION
    private void authorizeUpdate(
            Long websiteId,
            Opportunity opportunity,
            Authentication authentication
    ) {

        if (websitePermissionService.hasPermission(
                websiteId,
                authentication,
                "opportunity.update"
        )) {
            return;
        }

        boolean ownPermission =
                websitePermissionService.hasPermission(
                        websiteId,
                        authentication,
                        "opportunity.update_own"
                );

        Long userId = getUserId(authentication);

        if (!ownPermission
                || !opportunity.getCreatedBy().getId().equals(userId)) {

            throw new AccessDeniedException(
                    "You do not have permission to update this opportunity"
            );
        }
    }

    // DELETE/CLOSE AUTHORIZATION
    private void authorizeDelete(
            Long websiteId,
            Opportunity opportunity,
            Authentication authentication
    ) {

        if (websitePermissionService.hasPermission(
                websiteId,
                authentication,
                "opportunity.delete"
        )) {
            return;
        }

        boolean ownPermission =
                websitePermissionService.hasPermission(
                        websiteId,
                        authentication,
                        "opportunity.delete_own"
                );

        Long userId = getUserId(authentication);

        if (!ownPermission
                || !opportunity.getCreatedBy().getId().equals(userId)) {

            throw new AccessDeniedException(
                    "You do not have permission to close this opportunity"
            );
        }
    }

    // GET CURRENT APPLICATION USER
    private User getCurrentUser(Authentication authentication) {

        Long userId = getUserId(authentication);

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new EntityNotFoundException("User not found")
                );

        if (!user.isEnabled()) {
            throw new AccessDeniedException(
                    "Your account is disabled"
            );
        }

        return user;
    }

    private Long getUserId(Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal()
                instanceof WebsiteUserIdentity identity)
                || identity.getUserId() == null) {

            throw new AccessDeniedException(
                    "Application user authentication is required"
            );
        }

        return identity.getUserId();
    }

    private List<MediaAttachmentResponseDto> getOpportunityMedia(
            Long websiteId,
            Long opportunityId
    ) {

        return mediaAttachmentRepository
                .findAllByWebsite_IdAndEntityTypeAndEntityIdOrderByDisplayOrderAscAttachedAtAsc(
                        websiteId,
                        MediaAttachmentType.OPPORTUNITY,
                        opportunityId
                )
                .stream()
                .map(this::mapToMediaAttachmentResponse)
                .toList();
    }

    private Website getWebsite(Long websiteId) {

        return websiteRepository.findById(websiteId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Website not found")
                );
    }

    private void requirePermission(
            Long websiteId,
            Authentication authentication,
            String permission
    ) {

        if (!websitePermissionService.hasPermission(
                websiteId,
                authentication,
                permission
        )) {
            throw new AccessDeniedException(
                    "Missing permission: " + permission
            );
        }
    }

    private String generateSlug(String title) {

        return title.trim()
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }

    // ENTITY TO INTERNAL RESPONSE
    private OpportunityResponseDto mapToResponse(
            Opportunity opportunity
    ) {

        return new OpportunityResponseDto(
                opportunity.getId(),
                opportunity.getWebsite().getId(),
                opportunity.getCreatedBy().getId(),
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
                        ? opportunity.getReviewedBy().getId() : null,
                opportunity.getReviewedAt(),
                opportunity.getRejectionReason(),
                opportunity.getSuspensionReason(),
                opportunity.getPublishedAt(),
                opportunity.getCreatedAt(),
                opportunity.getUpdatedAt(),
                getOpportunityMedia(
                        opportunity.getWebsite().getId(),
                        opportunity.getId()
                )
        );
    }

    private List<MediaAttachmentResponseDto> getPublicOpportunityMedia(
            Long websiteId,
            Long opportunityId
    ) {

        return mediaAttachmentRepository
                .findAllByWebsite_IdAndEntityTypeAndEntityIdAndMedia_VisibilityOrderByDisplayOrderAscAttachedAtAsc(
                        websiteId,
                        MediaAttachmentType.OPPORTUNITY,
                        opportunityId,
                        MediaVisibility.PUBLIC
                )
                .stream()
                .map(this::mapToPublicMediaAttachmentResponse)
                .toList();
    }
    // ENTITY TO PUBLIC RESPONSE
    private OpportunityPublicResponseDto mapToPublicResponse(
            Opportunity opportunity
    ) {

        return new OpportunityPublicResponseDto(
                opportunity.getId(),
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
                opportunity.getPublishedAt(),
                getPublicOpportunityMedia(
                        opportunity.getWebsite().getId(),
                        opportunity.getId()
                )
        );
    }
    private MediaAttachmentResponseDto mapToMediaAttachmentResponse(
            MediaAttachment attachment
    ) {

        return new MediaAttachmentResponseDto(
                attachment.getId(),
                attachment.getMedia().getId(),
                attachment.getWebsite().getId(),
                attachment.getEntityType(),
                attachment.getEntityId(),
                attachment.getMedia().getOriginalFileName(),
                attachment.getMedia().getContentType(),
                attachment.getMedia().getMediaType(),
                attachment.getMedia().getFileSize(),
                attachment.getDisplayOrder(),
                attachment.isPrimaryMedia(),
                attachment.getAttachedBy().getId(),
                attachment.getAttachedAt(),
                "/api/v1/media/" + attachment.getMedia().getId() + "/download"
        );
    }

    private MediaAttachmentResponseDto mapToPublicMediaAttachmentResponse(
            MediaAttachment attachment
    ) {

        return new MediaAttachmentResponseDto(
                attachment.getId(),
                attachment.getMedia().getId(),
                attachment.getWebsite().getId(),
                attachment.getEntityType(),
                attachment.getEntityId(),
                attachment.getMedia().getOriginalFileName(),
                attachment.getMedia().getContentType(),
                attachment.getMedia().getMediaType(),
                attachment.getMedia().getFileSize(),
                attachment.getDisplayOrder(),
                attachment.isPrimaryMedia(),
                attachment.getAttachedBy().getId(),
                attachment.getAttachedAt(),
                "/api/v1/media/public/opportunities/"
                        + attachment.getEntityId()
                        + "/"
                        + attachment.getMedia().getId()
                        + "/download"
        );
    }
}
