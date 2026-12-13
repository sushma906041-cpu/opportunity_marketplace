package com.platform.ecom.opportunity_proposal.entity;

import com.platform.ecom.auth.entity.User;
import com.platform.ecom.opportunity.entity.Opportunity;
import com.platform.ecom.website.website.entity.Website;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "opportunity_proposals",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_proposal_website_opportunity_user",
                        columnNames = {
                                "website_id",
                                "opportunity_id",
                                "submitted_by"
                        }
                )
        },
        indexes = {
                @Index(
                        name = "idx_proposal_website",
                        columnList = "website_id"
                ),
                @Index(
                        name = "idx_proposal_opportunity",
                        columnList = "website_id, opportunity_id"
                ),
                @Index(
                        name = "idx_proposal_submitter",
                        columnList = "website_id, submitted_by"
                ),
                @Index(
                        name = "idx_proposal_status",
                        columnList = "website_id, status"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class OpportunityProposal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "website_id", nullable = false)
    private Website website;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "opportunity_id", nullable = false)
    private Opportunity opportunity;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "submitted_by", nullable = false)
    private User submittedBy;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String coverMessage;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String proposedSolution;

    @Column(columnDefinition = "TEXT")
    private String approach;

    @Column(columnDefinition = "TEXT")
    private String deliverables;

    @Column(length = 150)
    private String timeline;

    @Column(precision = 19, scale = 2)
    private BigDecimal proposedBudget;

    @Column(length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ProposalStatus status = ProposalStatus.SUBMITTED;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private User reviewedBy;

    private LocalDateTime reviewedAt;

    @Column(columnDefinition = "TEXT")
    private String responseMessage;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();

        if (status == null) {
            status = ProposalStatus.SUBMITTED;
        }

        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
