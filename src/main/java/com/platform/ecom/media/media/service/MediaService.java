package com.platform.ecom.media.media.service;

import com.platform.ecom.auth.entity.User;
import com.platform.ecom.auth.repository.UserRepository;
import com.platform.ecom.media.media.dto.response.MediaResponseDto;
import com.platform.ecom.media.media.entity.Media;
import com.platform.ecom.media.media.entity.MediaAttachmentType;
import com.platform.ecom.media.media.entity.MediaFileType;
import com.platform.ecom.media.media.entity.MediaVisibility;
import com.platform.ecom.media.media.repository.GoogleDriveStorageService;
import com.platform.ecom.media.media.repository.MediaAttachmentRepository;
import com.platform.ecom.media.media.repository.MediaRepository;
import com.platform.ecom.opportunity.entity.Opportunity;
import com.platform.ecom.opportunity.entity.OpportunityStatus;
import com.platform.ecom.opportunity.repository.OpportunityRepository;
import com.platform.ecom.website.website.access.WebsiteUserIdentity;
import com.platform.ecom.website.website.entity.Website;
import com.platform.ecom.website.website.repository.WebsiteRepository;
import com.platform.ecom.auth.service.permission.WebsitePermissionService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class MediaService {
    private final MediaRepository mediaRepository;
    private final WebsiteRepository websiteRepository;
    private final UserRepository userRepository;
    private final WebsitePermissionService websitePermissionService;
    private final GoogleDriveStorageService googleDriveStorageService;
    private final MediaAttachmentRepository mediaAttachmentRepository;
    private final OpportunityRepository opportunityRepository;

    public MediaService(
            MediaRepository mediaRepository,
            WebsiteRepository websiteRepository,
            UserRepository userRepository,
            WebsitePermissionService websitePermissionService,
            GoogleDriveStorageService googleDriveStorageService, MediaAttachmentRepository mediaAttachmentRepository, OpportunityRepository opportunityRepository
    ) {
        this.mediaRepository = mediaRepository;
        this.websiteRepository = websiteRepository;
        this.userRepository = userRepository;
        this.websitePermissionService = websitePermissionService;
        this.googleDriveStorageService = googleDriveStorageService;
        this.mediaAttachmentRepository = mediaAttachmentRepository;
        this.opportunityRepository = opportunityRepository;
    }

    public MediaResponseDto upload(
            Long websiteId,
            Authentication authentication,
            MultipartFile file
    ) throws IOException {

        requirePermission(websiteId, authentication, "media.upload");

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a file to upload");
        }

        if (file.getOriginalFilename() == null ||
                file.getOriginalFilename().isBlank()) {
            throw new IllegalArgumentException("Invalid file name");
        }

        String contentType = file.getContentType();

        if (contentType == null || contentType.isBlank()) {
            contentType = "application/octet-stream";
        }

        Long userId = getUserId(authentication);

        Website website = websiteRepository.findById(websiteId)
                .orElseThrow(() -> new IllegalArgumentException("Website not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        GoogleDriveStorageService.GoogleDriveUploadResult driveResult =
                googleDriveStorageService.upload(file);

        try {
            Media media = new Media();

            media.setWebsite(website);
            media.setUploadedBy(user);
            media.setGoogleDriveFileId(driveResult.fileId());
            media.setGoogleDriveWebViewLink(driveResult.webViewLink());
            media.setOriginalFileName(file.getOriginalFilename());
            media.setContentType(contentType);
            media.setMediaType(resolveMediaType(contentType));
            media.setFileSize(file.getSize());

            Media savedMedia = mediaRepository.save(media);

            return mapToResponse(savedMedia);

        } catch (RuntimeException exception) {

            // Avoid leaving an untracked file in Google Drive.
            try {
                googleDriveStorageService.delete(driveResult.fileId());
            } catch (IOException ignored) {
                // Log this failure in production.
            }

            throw exception;
        }
    }

    @Transactional(readOnly = true)
    public MediaResponseDto getMedia(
            Long websiteId,
            Long mediaId,
            Authentication authentication
    ) {

        requirePermission(websiteId, authentication, "media.view");

        Media media = findMedia(websiteId, mediaId);

        return mapToResponse(media);
    }

    @Transactional(readOnly = true)
    public List<MediaResponseDto> getAllMedia(
            Long websiteId,
            Authentication authentication
    ) {

        requirePermission(websiteId, authentication, "media.view");

        return mediaRepository.findAllByWebsite_IdOrderByUploadedAtDesc(websiteId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public void delete(
            Long websiteId,
            Long mediaId,
            Authentication authentication
    ) throws IOException {

        requirePermission(websiteId, authentication, "media.delete");

        Media media = findMedia(websiteId, mediaId);

        googleDriveStorageService.delete(media.getGoogleDriveFileId());

        mediaRepository.delete(media);
    }

    @Transactional(readOnly = true)
    public MediaDownload getDownload(
            Long websiteId,
            Long mediaId,
            Authentication authentication
    ) throws IOException {

        requirePermission(websiteId, authentication, "media.view");

        Media media = findMedia(websiteId, mediaId);

        InputStream inputStream = googleDriveStorageService.download(
                media.getGoogleDriveFileId()
        );

        return new MediaDownload(
                inputStream,
                media.getOriginalFileName(),
                media.getContentType()
        );
    }

    private Media findMedia(Long websiteId, Long mediaId) {

        return mediaRepository.findByIdAndWebsite_Id(mediaId, websiteId)
                .orElseThrow(() -> new IllegalArgumentException("Media not found"));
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
            throw new org.springframework.security.access.AccessDeniedException(
                    "You do not have permission: " + permission
            );
        }
    }

    private Long getUserId(Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Authentication required"
            );
        }

        Object principal = authentication.getPrincipal();

        if (!(principal instanceof WebsiteUserIdentity identity)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Only website users can perform this action"
            );
        }

        Long userId = identity.getUserId();

        if (userId == null) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Invalid website user"
            );
        }

        return userId;
    }

    private MediaFileType resolveMediaType(String contentType) {

        String type = contentType.toLowerCase(Locale.ROOT);

        if (type.startsWith("image/")) {
            return MediaFileType.IMAGE;
        }

        if (type.equals("application/pdf")) {
            return MediaFileType.PDF;
        }

        if (type.startsWith("video/")) {
            return MediaFileType.VIDEO;
        }

        return MediaFileType.OTHER;
    }

    @Transactional(readOnly = true)
    public MediaDownload getPublicOpportunityDownload(
            Long websiteId,
            Long opportunityId,
            Long mediaId
    ) throws IOException {

        Opportunity opportunity = opportunityRepository
                .findByIdAndWebsite_IdAndStatus(
                        opportunityId,
                        websiteId,
                        OpportunityStatus.PUBLISHED
                )
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Published opportunity not found"
                        )
                );

        var attachment = mediaAttachmentRepository
                .findByWebsite_IdAndMedia_IdAndEntityTypeAndEntityId(
                        websiteId,
                        mediaId,
                        MediaAttachmentType.OPPORTUNITY,
                        opportunity.getId()
                )
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Media attachment not found"
                        )
                );

        Media media = attachment.getMedia();

        if (media.getVisibility() != MediaVisibility.PUBLIC) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "This media is not publicly accessible"
            );
        }

        InputStream inputStream = googleDriveStorageService.download(
                media.getGoogleDriveFileId()
        );

        return new MediaDownload(
                inputStream,
                media.getOriginalFileName(),
                media.getContentType()
        );
    }

    private MediaResponseDto mapToResponse(Media media) {

        return new MediaResponseDto(
                media.getId(),
                media.getWebsite().getId(),
                media.getOriginalFileName(),
                media.getContentType(),
                media.getMediaType(),
                media.getFileSize(),
                media.getUploadedBy().getId(),
                media.getUploadedAt(),
                "/api/v1/media/" + media.getId() + "/download"
        );
    }

    public record MediaDownload(
            InputStream inputStream,
            String fileName,
            String contentType
    ) {
    }
}
