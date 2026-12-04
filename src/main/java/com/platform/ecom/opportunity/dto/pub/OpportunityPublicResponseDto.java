package com.platform.ecom.opportunity.dto.pub;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OpportunityPublicResponseDto (
        Long id,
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
        Long categoryId,
        String categoryName,
        LocalDateTime publishedAt
)
{
}
