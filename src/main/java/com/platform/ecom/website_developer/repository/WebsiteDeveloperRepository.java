package com.platform.ecom.website_developer.repository;

import com.platform.ecom.website_developer.entity.DeveloperStatus;
import com.platform.ecom.website_developer.entity.WebsiteDeveloper;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WebsiteDeveloperRepository
        extends JpaRepository<WebsiteDeveloper, Long> {


    Optional<WebsiteDeveloper> findByEmail(String email);

    boolean existsByEmail(String email);

    List<WebsiteDeveloper> findAllByStatus(DeveloperStatus status);

    List<WebsiteDeveloper> findAllByCreatedByOwnerId(Long ownerId);

    Optional<WebsiteDeveloper> findByIdAndStatus(
            Long id,
            DeveloperStatus status
    );
}
