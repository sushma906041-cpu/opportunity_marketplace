package com.platform.ecom.website_owner.repository;

import com.platform.ecom.website_owner.entity.WebsiteOwner;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WebsiteOwnerRepository
        extends JpaRepository<WebsiteOwner, Long> {

    Optional<WebsiteOwner> findByEmail(String email);


    boolean existsByEmail(String email);

    Optional<WebsiteOwner> findByIdAndEnabledTrue(Long id);
}
