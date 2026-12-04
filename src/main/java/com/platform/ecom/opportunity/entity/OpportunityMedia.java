package com.platform.ecom.opportunity.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "opportunity_media",
        indexes = {
                @Index(
                        name = "idx_opportunity_media_opportunity",
                        columnList = "opportunity_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class OpportunityMedia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "opportunity_id", nullable = false)
    private Opportunity opportunity;

    // Private object-storage key, not a publicly accessible URL
    @Column(nullable = false, length = 1000)
    private String storageKey;

    @Column(nullable = false, length = 255)
    private String originalFileName;

    @Column(nullable = false, length = 150)
    private String contentType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OpportunityMediaType mediaType;

    @Column(nullable = false)
    private Long fileSize;

    @Column(nullable = false)
    private Integer displayOrder = 0;

    @Column(nullable = false)
    private boolean primaryMedia = false;

    // Documents are restricted; access is checked by the backend
    @Column(nullable = false)
    private boolean restricted = true;

    @Column(nullable = false, updatable = false)
    private LocalDateTime uploadedAt;

    @PrePersist
    protected void onCreate() {
        uploadedAt = LocalDateTime.now();

        if (displayOrder == null) {
            displayOrder = 0;
        }
    }
}