package com.platform.ecom.subscription.entity;

import com.platform.ecom.website.website.entity.Website;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "website_subscriptions",
        indexes = {
                @Index(name = "idx_ws_sub_website", columnList = "website_id"),
                @Index(name = "idx_ws_sub_status", columnList = "status"),
                @Index(name = "idx_ws_sub_dates", columnList = "start_date,end_date")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WebsiteSubscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "website_id", nullable = false)
    private Website website;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private SubscriptionPlan plan;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private SubscriptionStatus status;

    // Commercial terms captured when this subscription is created.
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal basePriceAtStart;

    @Column(nullable = false, length = 10)
    private String currencyAtStart;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BillingInterval billingIntervalAtStart;

    @Column(name = "start_date", nullable = false)
    private LocalDateTime startDate;

    @Column(name = "end_date")
    private LocalDateTime endDate;

    private LocalDateTime nextBillingDate;

    @Column(nullable = false)
    private Boolean autoRenew;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();

        if (updatedAt == null) {
            updatedAt = createdAt;
        }

        if (autoRenew == null) {
            autoRenew = true;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
