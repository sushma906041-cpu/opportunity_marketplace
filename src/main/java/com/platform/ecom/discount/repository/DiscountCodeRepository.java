package com.platform.ecom.discount.repository;

import com.platform.ecom.discount.entity.DiscountCode;
import com.platform.ecom.subscription.entity.PlanType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DiscountCodeRepository
        extends JpaRepository<DiscountCode, Long> {

    Optional<DiscountCode> findByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCase(String code);

    List<DiscountCode> findAllByActiveTrue();

    List<DiscountCode> findAllByApplicablePlanTypeAndActiveTrue(
            PlanType planType
    );


    List<DiscountCode> findAllByOrderByCreatedAtDesc();
}
