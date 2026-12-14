package com.platform.ecom.media.dreamzone.repository;

import com.platform.ecom.media.dreamzone.entity.DreamZoneCalculation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DreamZoneCalculationRepository extends JpaRepository<DreamZoneCalculation, Long> {
    List<DreamZoneCalculation> findAllByWebsiteIdAndCreatedBySubjectOrderByCreatedAtDesc(
            Long websiteId, String createdBySubject);

    Optional<DreamZoneCalculation> findByIdAndWebsiteIdAndCreatedBySubject(
            Long id, Long websiteId, String createdBySubject);
}
