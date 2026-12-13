package com.platform.ecom.opportunity.entity;

import com.platform.ecom.auth.entity.User;
import com.platform.ecom.category.entity.Category;
import com.platform.ecom.website.website.entity.Website;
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
                        name = "uk_opportunity_website_slug",
                        columnNames = {"website_id", "slug"}
                )
        },
        indexes = {
                @Index(name = "idx_opportunity_website", columnList = "website_id"),
                @Index(name = "idx_opportunity_creator", columnList = "website_id, created_by"),
                @Index(name = "idx_opportunity_category", columnList = "website_id, category_id"),
                @Index(name = "idx_opportunity_status", columnList = "website_id, status")
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Opportunity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Website owning this opportunity
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "website_id", nullable = false)
    private Website website;

    // User who created this opportunity
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    // Category must belong to the same website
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

    // Publication workflow selected by the creator
    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private PublicationMode publicationMode;

    // User who reviewed the opportunity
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