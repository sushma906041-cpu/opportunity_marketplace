package com.platform.ecom.subscription.repository;

import com.platform.ecom.subscription.entity.SubscriptionStatus;
import com.platform.ecom.subscription.entity.WebsiteSubscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WebsiteSubscriptionRepository
        extends JpaRepository<WebsiteSubscription, Long> {

    Optional<WebsiteSubscription> findByWebsiteId(Long websiteId);

    List<WebsiteSubscription> findAllByStatus(SubscriptionStatus status);

    List<WebsiteSubscription> findByWebsiteIdOrderByCreatedAtDesc(Long websiteId);

    Optional<WebsiteSubscription> findFirstByWebsiteIdAndStatusOrderByCreatedAtDesc(
            Long websiteId,
            SubscriptionStatus status
    );

    boolean existsByWebsiteIdAndStatus(
            Long websiteId,
            SubscriptionStatus status
    );
}

