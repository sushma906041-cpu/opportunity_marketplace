package com.platform.ecom.discount.entity;

import com.platform.ecom.subscription.entity.PlanType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "discount_codes",
        indexes = {
                @Index(name = "idx_discount_active", columnList = "active"),
                @Index(name = "idx_discount_validity", columnList = "valid_from,valid_until")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_discount_code", columnNames = "code")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiscountCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private DiscountType discountType;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal discountValue;

    // Null means the coupon applies to both plan types.
    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private PlanType applicablePlanType;

    @Column(nullable = false)
    private LocalDateTime validFrom;

    @Column(nullable = false)
    private LocalDateTime validUntil;

    private Long maxUsage;

    private Long maxUsagePerAccount;

    @Column(nullable = false)
    private Boolean active;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();

        if (updatedAt == null) {
            updatedAt = createdAt;
        }

        if (active == null) {
            active = true;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
