package com.platform.ecom.media.media.service;


import com.platform.ecom.auth.entity.User;
import com.platform.ecom.auth.repository.UserRepository;
import com.platform.ecom.auth.service.permission.WebsitePermissionService;
import com.platform.ecom.media.media.dto.request.AttachMediaRequest;
import com.platform.ecom.media.media.dto.response.MediaAttachmentResponseDto;
import com.platform.ecom.media.media.entity.Media;
import com.platform.ecom.media.media.entity.MediaAttachment;
import com.platform.ecom.media.media.entity.MediaAttachmentType;
import com.platform.ecom.media.media.repository.MediaAttachmentRepository;
import com.platform.ecom.media.media.repository.MediaRepository;
import com.platform.ecom.opportunity.entity.Opportunity;
import com.platform.ecom.opportunity.repository.OpportunityRepository;
import com.platform.ecom.website.website.access.WebsiteUserIdentity;
import com.platform.ecom.website.website.entity.Website;
import com.platform.ecom.website.website.repository.WebsiteRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional

public class MediaAttachmentService {

    private final MediaAttachmentRepository attachmentRepository;
    private final MediaRepository mediaRepository;
    private final WebsiteRepository websiteRepository;
    private final UserRepository userRepository;
    private final OpportunityRepository opportunityRepository;
    private final WebsitePermissionService websitePermissionService;

    public MediaAttachmentService(
            MediaAttachmentRepository attachmentRepository,
            MediaRepository mediaRepository,
            WebsiteRepository websiteRepository,
            UserRepository userRepository,
            OpportunityRepository opportunityRepository,
            WebsitePermissionService websitePermissionService
    ) {
        this.attachmentRepository = attachmentRepository;
        this.mediaRepository = mediaRepository;
        this.websiteRepository = websiteRepository;
        this.userRepository = userRepository;
        this.opportunityRepository = opportunityRepository;
        this.websitePermissionService = websitePermissionService;
    }

    public MediaAttachmentResponseDto attach(
            Long websiteId,
            Authentication authentication,
            AttachMediaRequest request
    ) {

        requirePermission(websiteId, authentication, "media.attach");

        Long userId = getUserId(authentication);

        validateTarget(
                websiteId,
                request.entityType(),
                request.entityId()
        );

        Media media = mediaRepository.findByIdAndWebsite_Id(
                        request.mediaId(),
                        websiteId
                )
                .orElseThrow(() ->
                        new IllegalArgumentException("Media not found for this website")
                );

        if (attachmentRepository.existsByWebsite_IdAndMedia_IdAndEntityTypeAndEntityId(
                websiteId,
                media.getId(),
                request.entityType(),
                request.entityId()
        )) {
            throw new IllegalArgumentException(
                    "This media is already attached to this record"
            );
        }

        Website website = websiteRepository.findById(websiteId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Website not found")
                );

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        if (request.primaryMedia()) {
            removePreviousPrimary(
                    websiteId,
                    request.entityType(),
                    request.entityId()
            );
        }

        MediaAttachment attachment = new MediaAttachment();

        attachment.setWebsite(website);
        attachment.setMedia(media);
        attachment.setEntityType(request.entityType());
        attachment.setEntityId(request.entityId());
        attachment.setAttachedBy(user);
        attachment.setDisplayOrder(
                request.displayOrder() == null ? 0 : request.displayOrder()
        );
        attachment.setPrimaryMedia(request.primaryMedia());

        return mapToResponse(attachmentRepository.save(attachment));
    }

    @Transactional(readOnly = true)
    public List<MediaAttachmentResponseDto> getAttachments(
            Long websiteId,
            Authentication authentication,
            MediaAttachmentType entityType,
            Long entityId
    ) {

        requirePermission(websiteId, authentication, "media.view");

        validateTarget(websiteId, entityType, entityId);

        return attachmentRepository
                .findAllByWebsite_IdAndEntityTypeAndEntityIdOrderByDisplayOrderAscAttachedAtAsc(
                        websiteId,
                        entityType,
                        entityId
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public void detach(
            Long websiteId,
            Long attachmentId,
            Authentication authentication
    ) {

        requirePermission(websiteId, authentication, "media.detach");

        MediaAttachment attachment = attachmentRepository
                .findByIdAndWebsite_Id(attachmentId, websiteId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Media attachment not found")
                );

        attachmentRepository.delete(attachment);
    }

    private void validateTarget(
            Long websiteId,
            MediaAttachmentType entityType,
            Long entityId
    ) {

        if (entityType == null || entityId == null) {
            throw new IllegalArgumentException(
                    "Entity type and entity ID are required"
            );
        }

        switch (entityType) {

            case OPPORTUNITY -> opportunityRepository
                    .findByIdAndWebsite_Id(entityId, websiteId)
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Opportunity not found for this website"
                            )
                    );
        }
    }

    private void removePreviousPrimary(
            Long websiteId,
            MediaAttachmentType entityType,
            Long entityId
    ) {

        List<MediaAttachment> previousPrimary =
                attachmentRepository
                        .findAllByWebsite_IdAndEntityTypeAndEntityIdAndPrimaryMediaTrue(
                                websiteId,
                                entityType,
                                entityId
                        );

        previousPrimary.forEach(item -> item.setPrimaryMedia(false));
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
                    "You do not have permission: " + permission
            );
        }
    }

    private Long getUserId(Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Authentication required");
        }

        Object principal = authentication.getPrincipal();

        if (!(principal instanceof WebsiteUserIdentity identity)) {
            throw new AccessDeniedException(
                    "Only website users can perform this action"
            );
        }

        Long userId = identity.getUserId();

        if (userId == null) {
            throw new AccessDeniedException("Invalid website user");
        }

        return userId;
    }

    private MediaAttachmentResponseDto mapToResponse(
            MediaAttachment attachment
    ) {

        Media media = attachment.getMedia();

        return new MediaAttachmentResponseDto(
                attachment.getId(),
                media.getId(),
                attachment.getWebsite().getId(),
                attachment.getEntityType(),
                attachment.getEntityId(),
                media.getOriginalFileName(),
                media.getContentType(),
                media.getMediaType(),
                media.getFileSize(),
                attachment.getDisplayOrder(),
                attachment.isPrimaryMedia(),
                attachment.getAttachedBy().getId(),
                attachment.getAttachedAt(),
                "/api/v1/media/" + media.getId() + "/download"
        );
    }

}
