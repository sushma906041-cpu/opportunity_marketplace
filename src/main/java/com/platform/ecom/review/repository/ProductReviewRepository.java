package main.java.com.platform.ecom.review.repository;

import main.java.com.platform.ecom.auth.entity.User;
import main.java.com.platform.ecom.product.entity.Product;
import main.java.com.platform.ecom.review.entity.ProductReview;
import main.java.com.platform.ecom.review.entity.ReviewStatus;
import main.java.com.platform.ecom.store.entity.Store;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductReviewRepository extends JpaRepository<ProductReview , Long> {

    // Customer's review for a particular product
    Optional<ProductReview> findByIdAndCustomerAndProductAndStore(
            Long id,
            User customer,
            Product product,
            Store store
    );

    // Prevent duplicate reviews for the same product
    boolean existsByCustomerAndProduct(
            User customer,
            Product product
    );

    // Public: approved reviews for a product
    Page<ProductReview> findByStoreAndProductAndStatus(
            Store store,
            Product product,
            ReviewStatus status,
            Pageable pageable
    );

    // Admin: all reviews belonging to a store
    Page<ProductReview> findByStore(
            Store store,
            Pageable pageable
    );

    // Admin: filter by product, rating and status
    @Query("""
        SELECT r FROM ProductReview r
        WHERE r.store = :store
        AND (:productId IS NULL OR r.product.id = :productId)
        AND (:rating IS NULL OR r.rating = :rating)
        AND (:status IS NULL OR r.status = :status)
        """)
    Page<ProductReview> searchStoreReviews(
            @Param("store") Store store,
            @Param("productId") Long productId,
            @Param("rating") Integer rating,
            @Param("status") ReviewStatus status,
            Pageable pageable
    );

    // Find a review belonging to a particular store
    Optional<ProductReview> findByIdAndStore(
            Long id,
            Store store
    );

    // Rating summary for approved reviews
    @Query("""
        SELECT COUNT(r), COALESCE(AVG(r.rating), 0)
        FROM ProductReview r
        WHERE r.store = :store
        AND r.product = :product
        AND r.status = :status
        """)
    Object[] getRatingSummary(
            @Param("store") Store store,
            @Param("product") Product product,
            @Param("status") ReviewStatus status
    );

    // Count approved reviews by individual rating
    long countByStoreAndProductAndStatusAndRating(
            Store store,
            Product product,
            ReviewStatus status,
            Integer rating
    );
}
