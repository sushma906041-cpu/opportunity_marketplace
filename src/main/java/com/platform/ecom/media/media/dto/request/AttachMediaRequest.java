package com.platform.ecom.media.media.dto.request;

import com.platform.ecom.media.media.entity.MediaAttachmentType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record AttachMediaRequest(

        @NotNull(message = "Media ID is required")
        Long mediaId,

        @NotNull(message = "Entity type is required")
        MediaAttachmentType entityType,

        @NotNull(message = "Entity ID is required")
        Long entityId,

        @PositiveOrZero(message = "Display order must be zero or greater")
        Integer displayOrder,

        Boolean primaryMedia
) {
}
