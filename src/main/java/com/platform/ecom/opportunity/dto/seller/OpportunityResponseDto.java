package com.platform.ecom.opportunity.dto.seller;

import com.platform.ecom.opportunity.entity.OpportunityStatus;
import com.platform.ecom.opportunity.entity.PublicationMode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OpportunityResponseDto(

        Long id,
        Long sellerId,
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
        LocalDateTime updatedAt

) {
}
