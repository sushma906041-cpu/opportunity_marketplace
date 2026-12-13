package com.platform.ecom.opportunity.dto.response;

import com.platform.ecom.media.media.dto.response.MediaAttachmentResponseDto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OpportunityPublicResponseDto(

        Long id,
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
        LocalDateTime publishedAt,
        List<MediaAttachmentResponseDto> media
) {
}
