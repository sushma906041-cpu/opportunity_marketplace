package com.platform.ecom.media.media.entity;

import com.platform.ecom.auth.entity.User;
import com.platform.ecom.website.website.entity.Website;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "media_attachments",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_media_attachment_target",
                        columnNames = {
                                "website_id",
                                "media_id",
                                "entity_type",
                                "entity_id"
                        }
                )
        },
        indexes = {
                @Index(
                        name = "idx_media_attachment_target",
                        columnList = "website_id, entity_type, entity_id"
                ),
                @Index(
                        name = "idx_media_attachment_media",
                        columnList = "media_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor

public class MediaAttachment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "website_id", nullable = false)
    private Website website;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "media_id", nullable = false)
    private Media media;

    @Enumerated(EnumType.STRING)
    @Column(name = "entity_type", nullable = false, length = 30)
    private MediaAttachmentType entityType;

    @Column(name = "entity_id", nullable = false)
    private Long entityId;

    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 0;

    @Column(name = "primary_media", nullable = false)
    private boolean primaryMedia = false;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attached_by", nullable = false)
    private User attachedBy;

    @Column(name = "attached_at", nullable = false, updatable = false)
    private LocalDateTime attachedAt;

    @PrePersist
    protected void onCreate() {
        attachedAt = LocalDateTime.now();

        if (displayOrder == null) {
            displayOrder = 0;
        }
    }

}
