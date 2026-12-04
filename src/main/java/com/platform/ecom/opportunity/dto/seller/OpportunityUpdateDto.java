package com.platform.ecom.opportunity.dto.seller;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OpportunityUpdateDto(
        @NotBlank
        @Size(max = 180)
        String title,

        @NotNull
        Long categoryId,

        @Size(max = 500)
        String shortDescription
) {
}
