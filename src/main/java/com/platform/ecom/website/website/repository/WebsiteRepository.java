package com.platform.ecom.website.website.repository;

import com.platform.ecom.website.website.entity.Website;
import com.platform.ecom.website.website.entity.WebsiteStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WebsiteRepository extends
        JpaRepository<Website , Long> {

    List<Website> findByOwnerId(Long ownerId);

    Optional<Website> findByDomain(String domain);

    boolean existsByDomain(String domain);

    List<Website> findAllByOwnerId(Long ownerId);

    List<Website> findAllByCreatedByDeveloperId(Long developerId);

    List<Website> findAllByStatus(WebsiteStatus status);

    Optional<Website> findByIdAndOwnerId(Long websiteId, Long ownerId);

    boolean existsByIdAndStatus(Long id, WebsiteStatus status);
}
