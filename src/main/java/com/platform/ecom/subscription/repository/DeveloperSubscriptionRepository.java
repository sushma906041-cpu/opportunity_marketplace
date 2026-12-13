package com.platform.ecom.subscription.repository;

import com.platform.ecom.subscription.entity.DeveloperSubscription;
import com.platform.ecom.subscription.entity.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeveloperSubscriptionRepository
        extends JpaRepository<DeveloperSubscription, Long> {

    List<DeveloperSubscription> findByDeveloperIdOrderByCreatedAtDesc(
            Long developerId
    );

    Optional<DeveloperSubscription>
    findFirstByDeveloperIdAndStatusOrderByCreatedAtDesc(
            Long developerId,
            SubscriptionStatus status
    );

    boolean existsByDeveloperIdAndStatus(
            Long developerId,
            SubscriptionStatus status
    );

}
