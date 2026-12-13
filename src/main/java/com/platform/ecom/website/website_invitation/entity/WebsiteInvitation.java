package com.platform.ecom.website.website_invitation.entity;

import com.platform.ecom.website.website.entity.Website;
import com.platform.ecom.website.website_member.entity.MemberAccountType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "website_invitations",
        indexes = {
                @Index(name = "idx_invitation_website",
                        columnList = "website_id"),
                @Index(name = "idx_invitation_email",
                        columnList = "email"),
                @Index(name = "idx_invitation_token",
                        columnList = "token_hash")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WebsiteInvitation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "website_id", nullable = false)
    private Website website;

    @Column(nullable = false, length = 255)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private InvitationRole role;

    // Optional hint about the account type expected to accept.
    // The actual account must still be verified during acceptance.
    @Enumerated(EnumType.STRING)
    @Column(name = "invited_account_type", length = 30)
    private MemberAccountType invitedAccountType;

    // Store only a hash of the random invitation token.
    @Column(name = "token_hash", nullable = false, unique = true, length = 255)
    private String tokenHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private InvitationStatus status = InvitationStatus.PENDING;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    private LocalDateTime acceptedAt;

    private LocalDateTime createdAt;

    // Account that sent the invitation.
    @Enumerated(EnumType.STRING)
    @Column(name = "invited_by_account_type", nullable = false)
    private MemberAccountType invitedByAccountType;

    @Column(name = "invited_by_account_id", nullable = false)
    private Long invitedByAccountId;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
