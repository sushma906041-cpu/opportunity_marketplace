package com.platform.ecom.website.website.repository;

import com.platform.ecom.website.website.entity.WebsiteUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WebsiteUserRepository
        extends JpaRepository<WebsiteUser, Long> {
    Optional<WebsiteUser> findByWebsite_IdAndUser_Id(
            Long websiteId,
            Long userId
    );

    boolean existsByWebsite_IdAndUser_Id(
            Long websiteId,
            Long userId
    );

    Optional<WebsiteUser> findByWebsite_IdAndUser_Email(
            Long websiteId,
            String email
    );

    boolean existsByWebsite_IdAndUser_Email(
            Long websiteId,
            String email
    );
}
