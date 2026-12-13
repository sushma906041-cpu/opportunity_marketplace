package com.platform.ecom.discount.repository;

import com.platform.ecom.discount.entity.DiscountCodeUsage;
import com.platform.ecom.discount.entity.DiscountUsageStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DiscountCodeUsageRepository
               extends JpaRepository<DiscountCodeUsage , Long> {

    long countByDiscountCodeId(Long discountCodeId);

    long countByDiscountCodeIdAndAccountId(
            Long discountCodeId,
            Long accountId
    );

    long countByDiscountCodeIdAndStatus(
            Long discountCodeId,
            DiscountUsageStatus status
    );

    long countByDiscountCodeIdAndAccountTypeAndAccountIdAndStatus(
            Long discountCodeId,
            String accountType,
            Long accountId,
            DiscountUsageStatus status
    );

    Optional<DiscountCodeUsage> findByIdempotencyKey(String idempotencyKey);
}

