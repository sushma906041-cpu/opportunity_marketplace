package com.platform.ecom.subscription.repository;

import com.platform.ecom.subscription.entity.UsageMetricType;
import com.platform.ecom.subscription.entity.WebsiteUsageRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface WebsiteUsageRecordRepository
        extends JpaRepository<WebsiteUsageRecord, Long> {



    @Query("""
        SELECT COALESCE(SUM(u.quantity), 0)
        FROM WebsiteUsageRecord u
        WHERE u.subscription.id = :subscriptionId
          AND u.metricType = :metricType
          AND u.usageDate BETWEEN :startDate AND :endDate
        """)
    Long getTotalUsage(
            @Param("subscriptionId") Long subscriptionId,
            @Param("metricType") UsageMetricType metricType,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
