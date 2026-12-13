package com.platform.ecom.discount.entity;


import com.platform.ecom.subscription.entity.DeveloperSubscription;
import com.platform.ecom.subscription.entity.WebsiteSubscription;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "discount_code_usages",
        indexes = {
                @Index(name = "idx_discount_usage_code", columnList = "discount_code_id"),
                @Index(name = "idx_discount_usage_account", columnList = "account_type,account_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiscountCodeUsage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "discount_code_id", nullable = false)
    private DiscountCode discountCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "website_subscription_id")
    private WebsiteSubscription websiteSubscription;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "developer_subscription_id")
    private DeveloperSubscription developerSubscription;

    // WEBSITE_OWNER or WEBSITE_DEVELOPER
    @Column(name = "account_type", nullable = false, length = 30)
    private String accountType;

    // Owner ID or developer ID, depending on account_type.
    @Column(name = "account_id", nullable = false)
    private Long accountId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal originalAmount;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal discountAmount;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal finalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DiscountUsageStatus status;

    @Column(nullable = false, unique = true, length = 100)
    private String idempotencyKey;

    @Column(nullable = false)
    private LocalDateTime usedAt;
}
