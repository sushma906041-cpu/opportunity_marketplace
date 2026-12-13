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
    // CREATOR OPERATIONS


    Optional<Opportunity> findByIdAndWebsite_IdAndCreatedBy_Id(
            Long opportunityId,
            Long websiteId,
            Long userId
    );

    Page<Opportunity> findAllByWebsite_IdAndCreatedBy_IdAndStatusOrderByCreatedAtDesc(
            Long websiteId,
            Long userId,
            OpportunityStatus status,
            Pageable pageable
    );

    long countByWebsite_IdAndCreatedBy_Id(
            Long websiteId,
            Long userId
    );

    long countByWebsite_IdAndCreatedBy_IdAndStatus(
            Long websiteId,
            Long userId,
            OpportunityStatus status
    );

    // WEBSITE MANAGEMENT / REVIEW OPERATIONS


    List<Opportunity> findAllByWebsite_IdAndStatusOrderByCreatedAtAsc(
            Long websiteId,
            OpportunityStatus status
    );

    Optional<Opportunity> findByIdAndWebsite_IdAndStatus(
            Long opportunityId,
            Long websiteId,
            OpportunityStatus status
    );

    long countByWebsite_IdAndStatus(
            Long websiteId,
            OpportunityStatus status
    );

    // PUBLIC WEBSITE OPERATIONS


    // CATEGORY OPERATIONS

    Page<Opportunity> findAllByWebsite_IdAndCategory_IdAndStatusOrderByPublishedAtDesc(
            Long websiteId,
            Long categoryId,
            OpportunityStatus status,
            Pageable pageable
    );

    // SLUG VALIDATION


    // ?????????????????????????????????????????
    Optional<Opportunity> findByIdAndWebsite_Id(
            Long opportunityId,
            Long websiteId
    );

    Page<Opportunity> findAllByWebsite_IdAndCreatedBy_IdOrderByCreatedAtDesc(
            Long websiteId,
            Long userId,
            Pageable pageable
    );

    Page<Opportunity> findAllByWebsite_IdAndStatusOrderByCreatedAtAsc(
            Long websiteId,
            OpportunityStatus status,
            Pageable pageable
    );

    Page<Opportunity> findAllByWebsite_IdAndStatusOrderByPublishedAtDesc(
            Long websiteId,
            OpportunityStatus status,
            Pageable pageable
    );

    Optional<Opportunity> findByWebsite_IdAndSlugAndStatus(
            Long websiteId,
            String slug,
            OpportunityStatus status
    );

    boolean existsByWebsite_IdAndSlug(Long websiteId, String slug);

    boolean existsByWebsite_IdAndSlugAndIdNot(
            Long websiteId,
            String slug,
            Long opportunityId
    );
}