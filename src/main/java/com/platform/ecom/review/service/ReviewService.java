package main.java.com.platform.ecom.review.service;

import main.java.com.platform.ecom.auth.entity.User;
import main.java.com.platform.ecom.auth.repository.UserRepository;
import main.java.com.platform.ecom.product.entity.Product;
import main.java.com.platform.ecom.product.repository.ProductRepository;
import main.java.com.platform.ecom.review.dto.*;
import main.java.com.platform.ecom.review.entity.ProductReview;
import main.java.com.platform.ecom.review.entity.ReviewStatus;
import main.java.com.platform.ecom.review.mapper.ReviewMapper;
import main.java.com.platform.ecom.review.repository.ProductReviewRepository;
import main.java.com.platform.ecom.store.entity.Store;
import main.java.com.platform.ecom.store.entity.StoreStatus;
import main.java.com.platform.ecom.store.repository.StoreRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ReviewService {

    private final ProductReviewRepository reviewRepository;
    private final StoreRepository storeRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final ReviewMapper reviewMapper;

    public ReviewService(
            ProductReviewRepository reviewRepository,
            StoreRepository storeRepository,
            ProductRepository productRepository,
            UserRepository userRepository,
            ReviewMapper reviewMapper
    ) {
        this.reviewRepository = reviewRepository;
        this.storeRepository = storeRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.reviewMapper = reviewMapper;
    }

    // ==========================================
    // AUTHENTICATED USER
    // ==========================================

    private User getAuthenticatedUser() {

        var authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal()
                instanceof UserDetails userDetails)) {

            throw new RuntimeException(
                    "Authentication required"
            );
        }

        User user = userRepository.findByEmail(
                userDetails.getUsername()
        ).orElseThrow(() ->
                new RuntimeException("User not found")
        );

        if (!user.isEnabled()) {
            throw new RuntimeException(
                    "User account is disabled"
            );
        }

        return user;
    }

    // ==========================================
    // STORE VALIDATION
    // ==========================================

    private Store getActiveStore(String storeSlug) {

        Store store = storeRepository.findBySlug(storeSlug)
                .orElseThrow(() ->
                        new RuntimeException("Store not found")
                );

        if (store.getStatus() != StoreStatus.ACTIVE) {
            throw new RuntimeException(
                    "Store is inactive"
            );
        }

        return store;
    }

    // ==========================================
    // PRODUCT VALIDATION
    // ==========================================

    private Product getActiveProduct(
            Long productId,
            Store store
    ) {

        return productRepository
                .findByIdAndStoreAndActiveTrue(
                        productId,
                        store
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "Product not found or inactive"
                        )
                );
    }

    // ==========================================
    // ADMIN STORE
    // ==========================================

    private Store getAdminStore() {

        User admin = getAuthenticatedUser();

        if (admin.getStore() == null) {
            throw new RuntimeException(
                    "Store admin is not assigned to a store"
            );
        }

        Store store = admin.getStore();

        if (store.getStatus() != StoreStatus.ACTIVE) {
            throw new RuntimeException(
                    "Store is inactive"
            );
        }

        return store;
    }

    // ==========================================
    // GET APPROVED REVIEWS
    // ==========================================

    public Page<ReviewResponseDto> getApprovedReviews(
            String storeSlug,
            Long productId,
            Pageable pageable
    ) {

        Store store = getActiveStore(storeSlug);

        Product product = getActiveProduct(
                productId,
                store
        );

        return reviewRepository
                .findByStoreAndProductAndStatus(
                        store,
                        product,
                        ReviewStatus.APPROVED,
                        pageable
                )
                .map(reviewMapper::toDto);
    }

    // ==========================================
    // REVIEW SUMMARY
    // ==========================================

    public ReviewSummaryResponseDto getReviewSummary(
            String storeSlug,
            Long productId
    ) {

        Store store = getActiveStore(storeSlug);

        Product product = getActiveProduct(
                productId,
                store
        );

        Object[] result = reviewRepository.getRatingSummary(
                store,
                product,
                ReviewStatus.APPROVED
        );

        long totalReviews = ((Number) result[0]).longValue();

        double averageRating = ((Number) result[1]).doubleValue();

        long fiveStar = getRatingCount(store, product, 5);
        long fourStar = getRatingCount(store, product, 4);
        long threeStar = getRatingCount(store, product, 3);
        long twoStar = getRatingCount(store, product, 2);
        long oneStar = getRatingCount(store, product, 1);

        return new ReviewSummaryResponseDto(
                totalReviews,
                averageRating,
                fiveStar,
                fourStar,
                threeStar,
                twoStar,
                oneStar
        );
    }

    private long getRatingCount(
            Store store,
            Product product,
            int rating
    ) {

        return reviewRepository
                .countByStoreAndProductAndStatusAndRating(
                        store,
                        product,
                        ReviewStatus.APPROVED,
                        rating
                );
    }

    // ==========================================
    // CREATE REVIEW
    // ==========================================

    @Transactional
    public ReviewResponseDto createReview(
            String storeSlug,
            Long productId,
            ReviewCreateRequestDto request
    ) {

        User customer = getAuthenticatedUser();

        Store store = getActiveStore(storeSlug);

        Product product = getActiveProduct(
                productId,
                store
        );

        if (reviewRepository.existsByCustomerAndProduct(
                customer,
                product
        )) {
            throw new RuntimeException(
                    "You have already reviewed this product"
            );
        }

        ProductReview review = new ProductReview();

        review.setStore(store);
        review.setProduct(product);
        review.setCustomer(customer);

        review.setRating(request.rating());
        review.setTitle(request.title());
        review.setComment(request.comment());

        // Every new review requires moderation.
        review.setStatus(ReviewStatus.PENDING);

        ProductReview savedReview =
                reviewRepository.save(review);

        return reviewMapper.toDto(savedReview);
    }

    // ==========================================
    // UPDATE CUSTOMER REVIEW
    // ==========================================

    @Transactional
    public ReviewResponseDto updateReview(
            String storeSlug,
            Long productId,
            Long reviewId,
            ReviewUpdateRequestDto request
    ) {

        User customer = getAuthenticatedUser();

        Store store = getActiveStore(storeSlug);

        Product product = getActiveProduct(
                productId,
                store
        );

        ProductReview review = reviewRepository
                .findByIdAndCustomerAndProductAndStore(
                        reviewId,
                        customer,
                        product,
                        store
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "Review not found"
                        )
                );

        review.setRating(request.rating());
        review.setTitle(request.title());
        review.setComment(request.comment());

        // Edited reviews must be reviewed again.
        review.setStatus(ReviewStatus.PENDING);
        review.setModerationNote(null);
        review.setModeratedBy(null);

        return reviewMapper.toDto(
                reviewRepository.save(review)
        );
    }

    // ==========================================
    // DELETE CUSTOMER REVIEW
    // ==========================================

    @Transactional
    public void deleteCustomerReview(
            String storeSlug,
            Long productId,
            Long reviewId
    ) {

        User customer = getAuthenticatedUser();

        Store store = getActiveStore(storeSlug);

        Product product = getActiveProduct(
                productId,
                store
        );

        ProductReview review = reviewRepository
                .findByIdAndCustomerAndProductAndStore(
                        reviewId,
                        customer,
                        product,
                        store
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "Review not found"
                        )
                );

        reviewRepository.delete(review);
    }

    // ==========================================
    // ADMIN: GET STORE REVIEWS
    // ==========================================

    public Page<ReviewResponseDto> getStoreReviews(
            Long productId,
            Integer rating,
            ReviewStatus status,
            Pageable pageable
    ) {

        Store store = getAdminStore();

        if (rating != null && (rating < 1 || rating > 5)) {
            throw new RuntimeException(
                    "Rating must be between 1 and 5"
            );
        }

        if (productId != null) {

            Product product = productRepository
                    .findById(productId)
                    .orElseThrow(() ->
                            new RuntimeException(
                                    "Product not found"
                            )
                    );

            if (!product.getStore().getId()
                    .equals(store.getId())) {

                throw new RuntimeException(
                        "Product does not belong to your store"
                );
            }
        }

        return reviewRepository.searchStoreReviews(
                store,
                productId,
                rating,
                status,
                pageable
        ).map(reviewMapper::toDto);
    }

    // ==========================================
    // ADMIN: GET REVIEW DETAILS
    // ==========================================

    public ReviewResponseDto getStoreReview(
            Long reviewId
    ) {

        Store store = getAdminStore();

        ProductReview review = reviewRepository
                .findByIdAndStore(reviewId, store)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Review not found"
                        )
                );

        return reviewMapper.toDto(review);
    }

    // ==========================================
    // ADMIN: MODERATE REVIEW
    // ==========================================

    @Transactional
    public ReviewResponseDto moderateReview(
            Long reviewId,
            ReviewModerationRequestDto request
    ) {

        Store store = getAdminStore();

        User admin = getAuthenticatedUser();

        ProductReview review = reviewRepository
                .findByIdAndStore(reviewId, store)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Review not found"
                        )
                );

        if (request.status() == ReviewStatus.PENDING) {
            throw new RuntimeException(
                    "Admin cannot moderate a review to PENDING"
            );
        }

        review.setStatus(request.status());
        review.setModerationNote(
                request.moderationNote()
        );
        review.setModeratedBy(admin);

        return reviewMapper.toDto(
                reviewRepository.save(review)
        );
    }

    // ==========================================
    // ADMIN: DELETE REVIEW
    // ==========================================

    @Transactional
    public void deleteStoreReview(Long reviewId) {

        Store store = getAdminStore();

        ProductReview review = reviewRepository
                .findByIdAndStore(reviewId, store)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Review not found"
                        )
                );

        reviewRepository.delete(review);
    }
}

