package com.platform.ecom.media.media.dto.response;

import com.platform.ecom.media.media.entity.MediaAttachmentType;
import com.platform.ecom.media.media.entity.MediaFileType;

import java.time.LocalDateTime;

public record MediaAttachmentResponseDto (

        Long attachmentId,

        Long mediaId,

        Long websiteId,

        MediaAttachmentType entityType,

        Long entityId,

        String originalFileName,

        String contentType,

        MediaFileType mediaType,

        Long fileSize,

        Integer displayOrder,

        boolean primaryMedia,

        Long attachedById,

        LocalDateTime attachedAt,

        String downloadUrl


) {
}
