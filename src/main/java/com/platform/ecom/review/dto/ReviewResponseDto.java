package main.java.com.platform.ecom.review.dto;

import java.time.LocalDateTime;

public record ReviewResponseDto<ReviewStatus>(

        Long id,
        Long productId,
        String productName,
        String customerName,
        Integer rating,
        String title,
        String comment,
        ReviewStatus status,
        boolean verifiedPurchase,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
