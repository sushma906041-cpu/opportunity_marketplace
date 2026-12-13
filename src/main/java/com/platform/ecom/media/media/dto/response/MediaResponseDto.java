package com.platform.ecom.media.media.dto.response;

import com.platform.ecom.media.media.entity.MediaFileType;

import java.time.LocalDateTime;

public record MediaResponseDto (

        Long id,

        Long websiteId,

        String originalFileName,

        String contentType,

        MediaFileType mediaType,

        Long fileSize,

        Long uploadedById,

        LocalDateTime uploadedAt,

        String downloadUrl

){
}
