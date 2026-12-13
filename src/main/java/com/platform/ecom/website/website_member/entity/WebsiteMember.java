package com.platform.ecom.website.website_member.entity;


import com.platform.ecom.website.website.entity.Website;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "website_members",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_website_member_account",
                        columnNames = {"website_id", "account_type", "account_id"}
                )
        },
        indexes = {
                @Index(name = "idx_website_member_account",
                        columnList = "account_type,account_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class WebsiteMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "website_id", nullable = false)
    private Website website;

    // Identifies which account table contains the member.
    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false)
    private MemberAccountType accountType;

    // ID from the corresponding account table.
    @Column(name = "account_id", nullable = false)
    private Long accountId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WebsiteMemberRole memberRole;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private WebsiteMemberStatus status = WebsiteMemberStatus.ACTIVE;

    private LocalDateTime joinedAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        joinedAt = LocalDateTime.now();
        updatedAt = joinedAt;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}