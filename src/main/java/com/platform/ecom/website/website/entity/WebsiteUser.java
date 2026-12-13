package com.platform.ecom.website.website.entity;

import com.platform.ecom.auth.entity.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "website_users",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_website_user",
                        columnNames = {"website_id", "user_id"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_website_users_website",
                        columnList = "website_id"
                ),
                @Index(
                        name = "idx_website_users_user",
                        columnList = "user_id"
                ),
                @Index(
                        name = "idx_website_users_status",
                        columnList = "website_id , status"
                )
        }
)
public class WebsiteUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Website to which the user belongs
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "website_id", nullable = false)
    private Website website;

    // Global authenticated user account
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Website-specific membership status
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private WebsiteUserStatus status = WebsiteUserStatus.PENDING;

    // Website-specific email verification
    @Column(nullable = false)
    private boolean emailVerified = false;

    // Last successful authentication for this website
    private LocalDateTime authenticatedAt;

    // Last recorded access to this website
    private LocalDateTime lastAccessAt;

    @Column
    private LocalDateTime joinedAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {

        LocalDateTime now = LocalDateTime.now();

        if (createdAt == null) {
            createdAt = now;
        }

        if (status == WebsiteUserStatus.ACTIVE && joinedAt == null) {
            joinedAt = now;
        }

        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {

        if (status == WebsiteUserStatus.ACTIVE && joinedAt == null) {
            joinedAt = LocalDateTime.now();
        }

        updatedAt = LocalDateTime.now();
    }

    public WebsiteUser() {
    }

    public WebsiteUser(Website website, User user) {
        this.website = website;
        this.user = user;
        this.status = WebsiteUserStatus.PENDING;
        this.emailVerified = false;
    }

    public Long getId() {
        return id;
    }

    public Website getWebsite() {
        return website;
    }

    public void setWebsite(Website website) {
        this.website = website;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public WebsiteUserStatus getStatus() {
        return status;
    }

    public void setStatus(WebsiteUserStatus status) {
        this.status = status;
    }

    public boolean isEmailVerified() {
        return emailVerified;
    }

    public void setEmailVerified(boolean emailVerified) {
        this.emailVerified = emailVerified;
    }

    public LocalDateTime getAuthenticatedAt() {
        return authenticatedAt;
    }

    public void setAuthenticatedAt(LocalDateTime authenticatedAt) {
        this.authenticatedAt = authenticatedAt;
    }

    public LocalDateTime getLastAccessAt() {
        return lastAccessAt;
    }

    public void setLastAccessAt(LocalDateTime lastAccessAt) {
        this.lastAccessAt = lastAccessAt;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}

