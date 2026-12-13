package com.platform.ecom.category.repository;

import com.platform.ecom.category.entity.Category;
import com.platform.ecom.category.entity.CategoryStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category,Long> {

    // ==========================================
    // WEBSITE CATEGORY OPERATIONS
    // ==========================================


    // ==========================================
    // SLUG VALIDATION
    // ==========================================


    Optional<Category> findByIdAndWebsite_IdAndCreatedBy_Id(
            Long categoryId,
            Long websiteId,
            Long sellerId
    );

    // ==========================================
    // ADMIN / REVIEW OPERATIONS
    // ==========================================

    List<Category> findAllByWebsite_IdAndStatusOrderByCreatedAtAsc(
            Long websiteId,
            CategoryStatus status
    );

    List<Category> findAllByWebsite_IdAndStatusInOrderByCreatedAtDesc(
            Long websiteId,
            List<CategoryStatus> statuses
    );

    // ??????????????????????????????????????????////
    List<Category> findAllByWebsite_IdOrderByNameAsc(Long websiteId);

    List<Category> findAllByWebsite_IdAndStatusOrderByNameAsc(
            Long websiteId,
            CategoryStatus status
    );

    Optional<Category> findByIdAndWebsite_Id(
            Long categoryId,
            Long websiteId
    );

    Optional<Category> findByIdAndWebsite_IdAndStatus(
            Long categoryId,
            Long websiteId,
            CategoryStatus status
    );

    Optional<Category> findBySlugAndWebsite_IdAndStatus(
            String slug,
            Long websiteId,
            CategoryStatus status
    );

    boolean existsByWebsite_IdAndSlug(Long websiteId, String slug);

    boolean existsByWebsite_IdAndSlugAndIdNot(
            Long websiteId,
            String slug,
            Long categoryId
    );

    List<Category> findAllByWebsite_IdAndCreatedBy_IdOrderByCreatedAtDesc(
            Long websiteId,
            Long userId
    );


}