package com.platform.ecom.subscription.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

import static org.aspectj.weaver.tools.cache.SimpleCacheFactory.enabled;

@Entity
@Table(
        name = "subscription_plan_features",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_plan_feature_resource",
                        columnNames = {"plan_id", "feature_code", "resource_code"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubscriptionPlanFeature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private SubscriptionPlan plan;

    @Column(nullable = false, length = 80)
    private String featureCode;

    @Column(nullable = false, length = 100)
    @Builder.Default
    private String resourceCode = "*";

    @Column(nullable = false)
    private Long includedQuantity;

    @Column(nullable = false, length = 30)
    private String unit;

    @Column(nullable = false)
    private Long overageUnitSize;

    @Column(nullable = false, precision = 12, scale = 4)
    private BigDecimal overageUnitPrice;


    @Column(nullable = false)
    private Boolean overageAllowed;

    @PrePersist
    protected void onCreate() {
        if (resourceCode == null) {
            resourceCode = "*";
        }

        if (includedQuantity == null) {
            includedQuantity = 0L;
        }

        if (overageUnitSize == null || overageUnitSize <= 0) {
            overageUnitSize = 1L;
        }

        if (overageUnitPrice == null) {
            overageUnitPrice = BigDecimal.ZERO;
        }

        if (enabled == null) {
            enabled = true;
        }
    }
}
