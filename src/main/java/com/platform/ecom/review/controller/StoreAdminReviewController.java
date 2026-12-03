package main.java.com.platform.ecom.review.controller;


import lombok.RequiredArgsConstructor;
import main.java.com.platform.ecom.review.dto.ReviewModerationRequestDto;
import main.java.com.platform.ecom.review.dto.ReviewResponseDto;
import main.java.com.platform.ecom.review.entity.ReviewStatus;
import main.java.com.platform.ecom.review.service.ReviewService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/store-admin/reviews")
@PreAuthorize("hasAuthority('ROLE_STORE_ADMIN')")
public class StoreAdminReviewController {

    private final ReviewService reviewService;

    @GetMapping
    public ResponseEntity<Page<ReviewResponseDto>> getStoreReviews(
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) Integer rating,
            @RequestParam(required = false) ReviewStatus status,
            Pageable pageable) {

        return ResponseEntity.ok(
                reviewService.getStoreReviews(
                        productId, rating, status, pageable
                )
        );
    }

    @GetMapping("/{reviewId}")
    public ResponseEntity<ReviewResponseDto> getReview(
            @PathVariable Long reviewId) {

        return ResponseEntity.ok(
                reviewService.getStoreReview(reviewId)
        );
    }

    @PatchMapping("/{reviewId}/moderation")
    public ResponseEntity<ReviewResponseDto> moderateReview(
            @PathVariable Long reviewId,
            @RequestBody ReviewModerationRequestDto request) {

        return ResponseEntity.ok(
                reviewService.moderateReview(reviewId, request)
        );
    }

    @DeleteMapping("/{reviewId}")
    public ResponseEntity<Void> deleteReview(
            @PathVariable Long reviewId) {

        reviewService.deleteStoreReview(reviewId);

        return ResponseEntity.noContent().build();
    }
}
