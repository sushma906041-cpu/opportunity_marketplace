package com.platform.ecom.opportunity.dto.pub;

import com.platform.ecom.opportunity.entity.OpportunityMediaType;

import java.time.LocalDateTime;

public record OpportunityMediaResponseDto(
        Long id,
        Long opportunityId,
        String originalFileName,
        String contentType,
        OpportunityMediaType mediaType,
        Long fileSize,
        Integer displayOrder,
        boolean primaryMedia,
        String accessUrl,
        LocalDateTime uploadedAt
) {}
