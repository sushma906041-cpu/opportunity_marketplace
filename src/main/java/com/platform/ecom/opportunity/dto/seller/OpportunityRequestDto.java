package com.platform.ecom.opportunity.dto.seller;

import com.platform.ecom.opportunity.entity.PublicationMode;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record OpportunityRequestDto(

        @NotBlank
        @Size(max = 180)
        String title,

        @NotNull
        Long categoryId,

        @Size(max = 500)
        String shortDescription,

        String detailedDescription,

        @Size(max = 100)
        String opportunityType,

        String technologyInformation,

        @Size(max = 100)
        String country,

        @Size(max = 150)
        String territory,

        @Size(max = 150)
        String industry,

        String projectDescription,

        String commercialStructure,

        @DecimalMin("0.00")
        @Digits(integer = 17, fraction = 2)
        BigDecimal indicativeValue,

        @Pattern(regexp = "^[A-Z]{3}$",
                message = "Currency must be a 3-letter uppercase code")
        String currency,

        @NotNull
        PublicationMode publicationMode


) {}
