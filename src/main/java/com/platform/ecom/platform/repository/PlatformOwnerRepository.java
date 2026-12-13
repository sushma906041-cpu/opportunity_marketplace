package com.platform.ecom.platform.repository;

import com.platform.ecom.platform.entity.PlatformOwner;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PlatformOwnerRepository extends
        JpaRepository<PlatformOwner , Long> {

    Optional<PlatformOwner> findByEmail(String email);

    boolean existsByEmail(String email);


}
