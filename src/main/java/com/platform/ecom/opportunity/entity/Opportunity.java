package com.platform.ecom.opportunity.entity;

import com.platform.ecom.auth.entity.User;
import com.platform.ecom.category.entity.Category;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "opportunities",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_opportunity_slug",
                        columnNames = "slug"
                )
        },
        indexes = {
                @Index(name = "idx_opportunity_seller", columnList = "seller_id"),
                @Index(name = "idx_opportunity_category", columnList = "category_id"),
                @Index(name = "idx_opportunity_status", columnList = "status")
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Opportunity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Seller who owns this opportunity
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;

    // Every opportunity must belong to an approved global category
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(nullable = false, length = 200)
    private String slug;

    @Column(length = 500)
    private String shortDescription;

    @Column(columnDefinition = "TEXT")
    private String detailedDescription;

    @Column(length = 100)
    private String opportunityType;

    @Column(columnDefinition = "TEXT")
    private String technologyInformation;

    @Column(length = 100)
    private String country;

    @Column(length = 150)
    private String territory;

    @Column(length = 150)
    private String industry;

    @Column(columnDefinition = "TEXT")
    private String projectDescription;

    @Column(columnDefinition = "TEXT")
    private String commercialStructure;

    @Column(precision = 19, scale = 2)
    private BigDecimal indicativeValue;

    @Column(length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OpportunityStatus status = OpportunityStatus.DRAFT;

    // Records which publication route the seller selected
    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private PublicationMode publicationMode;

    // Admin review information
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private User reviewedBy;

    private LocalDateTime reviewedAt;

    @Column(length = 1000)
    private String rejectionReason;

    @Column(length = 1000)
    private String suspensionReason;

    private LocalDateTime publishedAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();

        if (status == null) {
            status = OpportunityStatus.DRAFT;
        }

        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}