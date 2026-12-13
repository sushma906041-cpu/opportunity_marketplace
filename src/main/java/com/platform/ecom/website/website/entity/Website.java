package com.platform.ecom.website.website.entity;

import com.platform.ecom.website_owner.entity.WebsiteOwner;
import com.platform.ecom.website_developer.entity.WebsiteDeveloper;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "websites")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Website {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String websiteName;

    @Column(nullable = false, unique = true, length = 255)
    private String domain;

    @Column(length = 500)
    private String description;

    // Current legal/business owner of this website
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = true)
    private WebsiteOwner owner;

    // Developer who originally created this website.
    // This does not change when ownership is transferred.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_developer_id")
    private WebsiteDeveloper createdByDeveloper;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private WebsiteStatus status = WebsiteStatus.ACTIVE;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
