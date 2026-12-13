package com.platform.ecom.media.media.repository;

import com.platform.ecom.media.media.entity.MediaAttachment;
import com.platform.ecom.media.media.entity.MediaAttachmentType;
import com.platform.ecom.media.media.entity.MediaVisibility;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MediaAttachmentRepository
        extends JpaRepository<MediaAttachment, Long> {

    List<MediaAttachment>
    findAllByWebsite_IdAndEntityTypeAndEntityIdOrderByDisplayOrderAscAttachedAtAsc(
            Long websiteId,
            MediaAttachmentType entityType,
            Long entityId
    );

    Optional<MediaAttachment> findByIdAndWebsite_Id(
            Long attachmentId,
            Long websiteId
    );

    Optional<MediaAttachment> findByWebsite_IdAndMedia_IdAndEntityTypeAndEntityId(
            Long websiteId,
            Long mediaId,
            MediaAttachmentType entityType,
            Long entityId
    );

    boolean existsByWebsite_IdAndMedia_IdAndEntityTypeAndEntityId(
            Long websiteId,
            Long mediaId,
            MediaAttachmentType entityType,
            Long entityId
    );

    List<MediaAttachment> findAllByWebsite_IdAndEntityTypeAndEntityIdAndPrimaryMediaTrue(
            Long websiteId,
            MediaAttachmentType entityType,
            Long entityId
    );

    void deleteByIdAndWebsite_Id(Long attachmentId, Long websiteId);

    void deleteAllByWebsite_IdAndEntityTypeAndEntityId(
            Long websiteId,
            MediaAttachmentType entityType,
            Long entityId
    );

    List<MediaAttachment>
    findAllByWebsite_IdAndEntityTypeAndEntityIdAndMedia_VisibilityOrderByDisplayOrderAscAttachedAtAsc(
            Long websiteId,
            MediaAttachmentType entityType,
            Long entityId,
            MediaVisibility visibility
    );



}
