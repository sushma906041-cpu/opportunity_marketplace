package main.java.com.platform.ecom.review.dto;

public record ReviewSummaryResponseDto(
        Long productId,
        Double averageRating,
        Long totalReviews,
        Long fiveStar,
        Long fourStar,
        Long threeStar,
        Long twoStar
) {
}
