package com.platform.ecom.subscription.repository;

import com.platform.ecom.subscription.entity.PlanType;
import com.platform.ecom.subscription.entity.SubscriptionPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubscriptionPlanRepository
        extends JpaRepository<SubscriptionPlan, Long> {

    List<SubscriptionPlan> findAllByPlanTypeAndActiveTrue(PlanType planType);

    Optional<SubscriptionPlan> findByPlanTypeAndPlanCode(
            PlanType planType,
            String planCode
    );

    boolean existsByPlanTypeAndPlanCode(
            PlanType planType,
            String planCode
    );

    boolean existsByPlanCodeAndVersion(String planCode, Integer version);

    Optional<SubscriptionPlan> findByPlanCodeAndVersion(
            String planCode, Integer version
    );

    List<SubscriptionPlan> findByPlanTypeAndActiveTrue(PlanType planType);

    List<SubscriptionPlan> findByActiveTrue();

    Optional<SubscriptionPlan> findTopByPlanCodeOrderByVersionDesc(
            String planCode
    );
}
