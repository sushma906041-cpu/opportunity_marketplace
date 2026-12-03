package main.java.com.platform.ecom.review.controller;


import main.java.com.platform.ecom.review.dto.ReviewCreateRequestDto;
import main.java.com.platform.ecom.review.dto.ReviewResponseDto;
import main.java.com.platform.ecom.review.dto.ReviewSummaryResponseDto;
import main.java.com.platform.ecom.review.dto.ReviewUpdateRequestDto;
import main.java.com.platform.ecom.review.service.ReviewService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(
        "/api/public/stores/{storeKey}/products/{productId}/reviews"
)
public class PublicReviewController {

    private final ReviewService reviewService;

    public PublicReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping
    public ResponseEntity<Page<ReviewResponseDto>> getReviews(
            @PathVariable String storeSlug,
            @PathVariable Long productId,
            Pageable pageable) {

        return ResponseEntity.ok(
                reviewService.getApprovedReviews(
                        storeSlug, productId, pageable
                )
        );
    }

    @GetMapping("/summary")
    public ResponseEntity<ReviewSummaryResponseDto> getReviewSummary(
            @PathVariable String storeSlug,
            @PathVariable Long productId) {

        return ResponseEntity.ok(
                reviewService.getReviewSummary(storeSlug, productId)
        );
    }

    @PostMapping
    public ResponseEntity<ReviewResponseDto> createReview(
            @PathVariable String storeSlug,
            @PathVariable Long productId,
            @RequestBody ReviewCreateRequestDto request) {

        return ResponseEntity.ok(
                reviewService.createReview(
                        storeSlug, productId, request
                )
        );
    }

    @PutMapping("/{reviewId}")
    public ResponseEntity<ReviewResponseDto> updateReview(
            @PathVariable String storeSlug,
            @PathVariable Long productId,
            @PathVariable Long reviewId,
            @RequestBody ReviewUpdateRequestDto request) {

        return ResponseEntity.ok(
                reviewService.updateReview(
                        storeSlug, productId, reviewId, request
                )
        );
    }

    @DeleteMapping("/{reviewId}")
    public ResponseEntity<Void> deleteReview(
            @PathVariable String storeSlug,
            @PathVariable Long productId,
            @PathVariable Long reviewId) {

        reviewService.deleteCustomerReview(
                storeSlug, productId, reviewId
        );

        return ResponseEntity.noContent().build();
    }
}
