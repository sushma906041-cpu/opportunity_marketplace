package com.platform.ecom.subscription.entity;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "website_usage_records",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_website_usage_daily",
                        columnNames = {
                                "subscription_id",
                                "usage_date",
                                "metric_type",
                                "resource_code"
                        }
                )
        },
        indexes = {
                @Index(
                        name = "idx_usage_subscription_date",
                        columnList = "subscription_id,usage_date"
                ),
                @Index(
                        name = "idx_usage_resource",
                        columnList = "resource_code"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WebsiteUsageRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subscription_id", nullable = false)
    private WebsiteSubscription subscription;

    @Enumerated(EnumType.STRING)
    @Column(name = "metric_type", nullable = false, length = 30)
    private UsageMetricType metricType;

    @Column(name = "resource_code", nullable = false, length = 100)
    private String resourceCode;

    @Column(name = "usage_date", nullable = false)
    private LocalDate usageDate;

    @Column(nullable = false)
    private Long quantity;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();

        if (updatedAt == null) {
            updatedAt = createdAt;
        }

        if (quantity == null) {
            quantity = 0L;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
