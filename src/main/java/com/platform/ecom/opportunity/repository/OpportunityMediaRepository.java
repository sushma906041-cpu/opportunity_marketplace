package com.platform.ecom.opportunity.repository;

import com.platform.ecom.opportunity.entity.OpportunityMedia;
import com.platform.ecom.opportunity.entity.OpportunityMediaType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OpportunityMediaRepository
        extends JpaRepository<OpportunityMedia, Long> {

    // ==========================================
    // MEDIA LISTING
    // ==========================================

    // Get all media belonging to an opportunity
    List<OpportunityMedia> findAllByOpportunity_IdOrderByDisplayOrderAsc(
            Long opportunityId
    );

    // Get media ordered by display order and upload time
    List<OpportunityMedia> findAllByOpportunity_IdOrderByDisplayOrderAscUploadedAtAsc(
            Long opportunityId
    );

    // Get media belonging to a particular opportunity and type
    List<OpportunityMedia> findAllByOpportunity_IdAndMediaTypeOrderByDisplayOrderAsc(
            Long opportunityId,
            OpportunityMediaType mediaType
    );

    // ==========================================
    // MEDIA LOOKUP
    // ==========================================

    // Find media only within its opportunity
    Optional<OpportunityMedia> findByIdAndOpportunity_Id(
            Long mediaId,
            Long opportunityId
    );

    // Find the primary media of an opportunity
    Optional<OpportunityMedia> findFirstByOpportunity_IdAndPrimaryMediaTrue(
            Long opportunityId
    );

    // Find media by its private Google Drive file ID
    Optional<OpportunityMedia> findByStorageKey(String storageKey);

    // ==========================================
    // MEDIA COUNTS
    // ==========================================

    // Count all uploaded media
    long countByOpportunity_Id(Long opportunityId);

    // Count media by type
    long countByOpportunity_IdAndMediaType(
            Long opportunityId,
            OpportunityMediaType mediaType
    );

    // ==========================================
    // MEDIA DELETION
    // ==========================================

    // Delete a particular media item within an opportunity
    void deleteByIdAndOpportunity_Id(
            Long mediaId,
            Long opportunityId
    );

    // Delete all media belonging to an opportunity
    void deleteAllByOpportunity_Id(Long opportunityId);
}