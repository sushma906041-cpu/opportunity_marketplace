package com.platform.ecom.opportunity.service;

import com.platform.ecom.auth.entity.Role;
import com.platform.ecom.auth.entity.User;
import com.platform.ecom.auth.repository.UserRepository;
import com.platform.ecom.opportunity.dto.pub.OpportunityMediaResponseDto;
import com.platform.ecom.opportunity.entity.Opportunity;
import com.platform.ecom.opportunity.entity.OpportunityMedia;
import com.platform.ecom.opportunity.entity.OpportunityMediaType;
import com.platform.ecom.opportunity.entity.OpportunityStatus;
import com.platform.ecom.opportunity.repository.OpportunityMediaRepository;
import com.platform.ecom.opportunity.repository.OpportunityRepository;
import com.platform.ecom.opportunity.service.storage.OpportunityFileStorage;

import lombok.RequiredArgsConstructor;

import org.springframework.core.io.InputStreamResource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class OpportunityMediaService {

    private final OpportunityRepository opportunityRepository;
    private final OpportunityMediaRepository opportunityMediaRepository;
    private final UserRepository userRepository;
    private final OpportunityFileStorage fileStorage;

    private static final long MAX_IMAGE_SIZE = 10 * 1024 * 1024;
    private static final long MAX_PDF_SIZE = 25 * 1024 * 1024;

    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    private static final String PDF_TYPE = "application/pdf";

    /*
     * Upload an image or PDF to an opportunity.
     * Only the opportunity owner can upload files.
     */
    @Transactional
    public OpportunityMediaResponseDto uploadMedia(
            Long opportunityId,
            MultipartFile file,
            UserDetails userDetails
    ) throws IOException {

        User seller = getAuthenticatedUser(userDetails);

        if (seller.getRole() != Role.SELLER) {
            throw new AccessDeniedException("Only sellers can upload opportunity files.");
        }

        Opportunity opportunity = getSellerOpportunity(
                opportunityId,
                seller.getId()
        );

        validateOpportunityEditable(opportunity);

        OpportunityMediaType mediaType = validateFile(file);

        String storageKey = fileStorage.upload(
                file,
                "opportunity-" + opportunityId
        );

        try {
            OpportunityMedia media = new OpportunityMedia();

            media.setOpportunity(opportunity);
            media.setStorageKey(storageKey);
            media.setOriginalFileName(file.getOriginalFilename());
            media.setContentType(file.getContentType());
            media.setMediaType(mediaType);
            media.setFileSize(file.getSize());

            long existingFiles =
                    opportunityMediaRepository.countByOpportunity_Id(opportunityId);

            media.setDisplayOrder((int) existingFiles);

            // Automatically make the first uploaded image the primary image.
            boolean firstImage = mediaType == OpportunityMediaType.IMAGE
                    && opportunityMediaRepository
                    .findAllByOpportunity_IdOrderByDisplayOrderAsc(opportunityId)
                    .stream()
                    .noneMatch(item ->
                            item.getMediaType() == OpportunityMediaType.IMAGE
                    );

            media.setPrimaryMedia(firstImage);
            media.setRestricted(true);

            OpportunityMedia saved =
                    opportunityMediaRepository.save(media);

            return mapToResponse(saved);

        } catch (RuntimeException exception) {

            // Clean up the uploaded file if database saving fails.
            try {
                fileStorage.delete(storageKey);
            } catch (IOException cleanupException) {
                exception.addSuppressed(cleanupException);
            }

            throw exception;
        }
    }

    /*
     * Get all images and PDFs belonging to an opportunity.
     */
    @Transactional(readOnly = true)
    public List<OpportunityMediaResponseDto> getOpportunityMedia(
            Long opportunityId,
            UserDetails userDetails
    ) {

        User user = getAuthenticatedUser(userDetails);

        Opportunity opportunity = getOpportunity(opportunityId);

        validateMediaAccess(opportunity, user);

        return opportunityMediaRepository
                .findAllByOpportunity_IdOrderByDisplayOrderAsc(opportunityId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    /*
     * Download an opportunity image or PDF.
     * Registered and enabled users can download files
     * after the opportunity has been published.
     */
    @Transactional(readOnly = true)
    public InputStreamResource downloadMedia(
            Long opportunityId,
            Long mediaId,
            UserDetails userDetails
    ) throws IOException {

        User user = getAuthenticatedUser(userDetails);

        Opportunity opportunity = getOpportunity(opportunityId);

        validateMediaAccess(opportunity, user);

        OpportunityMedia media = opportunityMediaRepository
                .findByIdAndOpportunity_Id(mediaId, opportunityId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Media file not found.")
                );

        InputStream inputStream =
                fileStorage.download(media.getStorageKey());

        return new InputStreamResource(inputStream);
    }

    /*
     * Delete an uploaded file.
     * Only the seller who owns the opportunity can delete it.
     */
    @Transactional
    public void deleteMedia(
            Long opportunityId,
            Long mediaId,
            UserDetails userDetails
    ) throws IOException {

        User seller = getAuthenticatedUser(userDetails);

        if (seller.getRole() != Role.SELLER) {
            throw new AccessDeniedException("Only sellers can delete opportunity files.");
        }

        Opportunity opportunity = getSellerOpportunity(
                opportunityId,
                seller.getId()
        );

        validateOpportunityEditable(opportunity);

        OpportunityMedia media = opportunityMediaRepository
                .findByIdAndOpportunity_Id(mediaId, opportunityId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Media file not found.")
                );

        // Delete from storage first. Keep the database record if this fails.
        fileStorage.delete(media.getStorageKey());

        opportunityMediaRepository.delete(media);
    }

    /*
     * Validate the uploaded file.
     */
    private OpportunityMediaType validateFile(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a file.");
        }

        String contentType = file.getContentType();

        if (contentType == null) {
            throw new IllegalArgumentException("File type could not be determined.");
        }

        if (ALLOWED_IMAGE_TYPES.contains(contentType)) {

            if (file.getSize() > MAX_IMAGE_SIZE) {
                throw new IllegalArgumentException(
                        "Image size must not exceed 10 MB."
                );
            }

            return OpportunityMediaType.IMAGE;
        }

        if (PDF_TYPE.equals(contentType)) {

            if (file.getSize() > MAX_PDF_SIZE) {
                throw new IllegalArgumentException(
                        "PDF size must not exceed 25 MB."
                );
            }

            return OpportunityMediaType.PDF;
        }

        throw new IllegalArgumentException(
                "Only JPEG, PNG, WebP images and PDF files are allowed."
        );
    }

    /*
     * Check whether the seller can still modify opportunity files.
     */
    private void validateOpportunityEditable(Opportunity opportunity) {

        if (opportunity.getStatus() != OpportunityStatus.DRAFT
                && opportunity.getStatus() != OpportunityStatus.REJECTED) {

            throw new IllegalStateException(
                    "Files can only be modified while the opportunity is in DRAFT or REJECTED status."
            );
        }
    }

    /*
     * Registered users can view published opportunities.
     * The seller and administrators can access opportunities
     * even when they are not published.
     */
    private void validateMediaAccess(Opportunity opportunity, User user) {

        boolean isOwner = opportunity.getSeller().getId().equals(user.getId());

        boolean isAdmin = user.getRole() == Role.ADMIN
                || user.getRole() == Role.ADMIN_STAFF;

        boolean isPublished =
                opportunity.getStatus() == OpportunityStatus.PUBLISHED;

        if (!isOwner && !isAdmin && !isPublished) {
            throw new AccessDeniedException(
                    "You do not have permission to access these files."
            );
        }
    }

    private User getAuthenticatedUser(UserDetails userDetails) {

        if (userDetails == null) {
            throw new AccessDeniedException("Authentication is required.");
        }

        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() ->
                        new AccessDeniedException("User account not found.")
                );

        if (!user.isEnabled()) {
            throw new AccessDeniedException("Your account is disabled.");
        }

        return user;
    }

    private Opportunity getOpportunity(Long opportunityId) {

        return opportunityRepository.findById(opportunityId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Opportunity not found.")
                );
    }

    private Opportunity getSellerOpportunity(
            Long opportunityId,
            Long sellerId
    ) {

        return opportunityRepository
                .findByIdAndSeller_Id(opportunityId, sellerId)
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "Opportunity not found or you do not own it."
                        )
                );
    }

    private OpportunityMediaResponseDto mapToResponse(
            OpportunityMedia media
    ) {

        return new OpportunityMediaResponseDto(
                media.getId(),
                media.getOpportunity().getId(),
                media.getOriginalFileName(),
                media.getContentType(),
                media.getMediaType(),
                media.getFileSize(),
                media.getDisplayOrder(),
                media.isPrimaryMedia(),
                "/api/opportunities/"
                        + media.getOpportunity().getId()
                        + "/media/"
                        + media.getId()
                        + "/content",
                media.getUploadedAt()
        );
    }
}