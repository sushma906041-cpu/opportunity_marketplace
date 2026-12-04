package com.platform.ecom.opportunity.repository;

import com.platform.ecom.opportunity.entity.Opportunity;
import com.platform.ecom.opportunity.entity.OpportunityStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OpportunityRepository
        extends JpaRepository<Opportunity, Long> {

    // ==========================================
    // SELLER OPERATIONS
    // ==========================================

    // Get all opportunities created by a seller
    Page<Opportunity> findAllBySeller_IdOrderByCreatedAtDesc(
            Long sellerId,
            Pageable pageable
    );

    // Get a seller's specific opportunity
    Optional<Opportunity> findByIdAndSeller_Id(
            Long opportunityId,
            Long sellerId
    );

    // Get seller opportunities filtered by status
    Page<Opportunity> findAllBySeller_IdAndStatusOrderByCreatedAtDesc(
            Long sellerId,
            OpportunityStatus status,
            Pageable pageable
    );

    // Count seller opportunities
    long countBySeller_Id(Long sellerId);

    // Count seller opportunities by status
    long countBySeller_IdAndStatus(
            Long sellerId,
            OpportunityStatus status
    );

    // ==========================================
    // ADMIN OPERATIONS
    // ==========================================

    // Get opportunities waiting for review
    Page<Opportunity> findAllByStatusOrderByCreatedAtAsc(
            OpportunityStatus status,
            Pageable pageable
    );

    // Get all opportunities of a particular status
    List<Opportunity> findAllByStatusOrderByCreatedAtAsc(
            OpportunityStatus status
    );

    // Find an opportunity by ID and status
    Optional<Opportunity> findByIdAndStatus(
            Long opportunityId,
            OpportunityStatus status
    );

    // Count opportunities by status
    long countByStatus(OpportunityStatus status);

    // ==========================================
    // PUBLIC / BROKER / INVESTOR OPERATIONS
    // ==========================================

    // Get published opportunities
    Page<Opportunity> findAllByStatusOrderByPublishedAtDesc(
            OpportunityStatus status,
            Pageable pageable
    );

    // Find published opportunity by slug and status
    Optional<Opportunity> findBySlugAndStatus(
            String slug,
            OpportunityStatus status
    );

    // ==========================================
    // CATEGORY OPERATIONS
    // ==========================================

    // Get opportunities belonging to a category
    Page<Opportunity> findAllByCategory_IdAndStatusOrderByPublishedAtDesc(
            Long categoryId,
            OpportunityStatus status,
            Pageable pageable
    );

    // ==========================================
    // SLUG VALIDATION
    // ==========================================

    boolean existsBySlug(String slug);

    boolean existsBySlugAndIdNot(
            String slug,
            Long opportunityId
    );
}