package com.platform.ecom.category.dto.request;

import jakarta.validation.constraints.Size;

public record ReviewCategoryRequest(

        @Size(max = 500, message = "Rejection reason cannot exceed 500 characters")
        String rejectionReason
) {
}
