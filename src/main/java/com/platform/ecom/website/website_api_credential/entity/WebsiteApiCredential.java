package com.platform.ecom.website.website_api_credential.entity;

import com.platform.ecom.website.website.entity.Website;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "website_api_credentials",
        indexes = {
                @Index(name = "idx_api_credential_website",
                        columnList = "website_id"),
                @Index(name = "idx_api_credential_key",
                        columnList = "api_key_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WebsiteApiCredential {

    /*
    Each website can have multiple API credentials. For example:
- Production credential
- Development credential
- Integration credential
The database stores the API key identifier and a one-way hash of the secret.
The original secret is returned
only once when the credential is created.
     */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "website_id", nullable = false)
    private Website website;

    // Public identifier used to locate the credential.
    @Column(name = "api_key_id", nullable = false, unique = true, length = 100)
    private String apiKeyId;

    // Never store the original secret.
    @Column(name = "secret_hash", nullable = false, length = 255)
    private String secretHash;

    @Column(nullable = false, length = 100)
    private String credentialName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private ApiCredentialStatus status = ApiCredentialStatus.ACTIVE;

    private LocalDateTime expiresAt;

    private LocalDateTime lastUsedAt;

    private LocalDateTime createdAt;

    private LocalDateTime revokedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
