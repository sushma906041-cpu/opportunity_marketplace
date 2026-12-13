package com.platform.ecom.opportunity.dto.request;

import com.platform.ecom.opportunity.entity.PublicationMode;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateOpportunityRequest (

        @NotNull(message = "Category ID is required")
        Long categoryId,

        @NotBlank(message = "Title is required")
        @Size(max = 180, message = "Title cannot exceed 180 characters")
        String title,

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

        @DecimalMin(value = "0.0", inclusive = true,
                message = "Indicative value cannot be negative")
        @Digits(integer = 17, fraction = 2)
        BigDecimal indicativeValue,

        @Pattern(regexp = "^[A-Z]{3}$",
                message = "Currency must be a valid 3-letter uppercase code")
        String currency,

        @NotNull(message = "Publication mode is required")
        PublicationMode publicationMode

){
}
