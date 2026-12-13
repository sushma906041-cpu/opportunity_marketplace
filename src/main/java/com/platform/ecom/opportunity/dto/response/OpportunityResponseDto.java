package com.platform.ecom.opportunity.dto.response;

import com.platform.ecom.media.media.dto.response.MediaAttachmentResponseDto;
import com.platform.ecom.opportunity.entity.OpportunityStatus;
import com.platform.ecom.opportunity.entity.PublicationMode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OpportunityResponseDto(

        Long id,

        Long websiteId,

        Long createdById,

        Long categoryId,

        String categoryName,

        String title,

        String slug,

        String shortDescription,

        String detailedDescription,

        String opportunityType,

        String technologyInformation,

        String country,

        String territory,

        String industry,

        String projectDescription,

        String commercialStructure,

        BigDecimal indicativeValue,

        String currency,

        OpportunityStatus status,

        PublicationMode publicationMode,

        Long reviewedById,

        LocalDateTime reviewedAt,

        String rejectionReason,

        String suspensionReason,

        LocalDateTime publishedAt,

        LocalDateTime createdAt,

        LocalDateTime updatedAt,
        List<MediaAttachmentResponseDto> media

) {
}
