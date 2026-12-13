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
        name = "media",
        indexes = {
                @Index(name = "idx_media_website", columnList = "website_id"),
                @Index(name = "idx_media_uploaded_by", columnList = "uploaded_by"),
                @Index(name = "idx_media_drive_file", columnList = "google_drive_file_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Media {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "website_id", nullable = false)
    private Website website;

    @Column(name = "google_drive_file_id", nullable = false, unique = true, length = 255)
    private String googleDriveFileId;

    @Column(name = "google_drive_web_view_link", length = 2000)
    private String googleDriveWebViewLink;

    @Column(name = "original_file_name", nullable = false, length = 255)
    private String originalFileName;

    @Column(name = "content_type", nullable = false, length = 150)
    private String contentType;

    @Enumerated(EnumType.STRING)
    @Column(name = "media_type", nullable = false, length = 20)
    private MediaFileType mediaType;

    @Enumerated(EnumType.STRING)
    @Column(name = "visibility", nullable = false, length = 20)
    private MediaVisibility visibility = MediaVisibility.PRIVATE;

    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uploaded_by", nullable = false)
    private User uploadedBy;

    @Column(name = "uploaded_at", nullable = false, updatable = false)
    private LocalDateTime uploadedAt;

    @PrePersist
    protected void onCreate() {
        uploadedAt = LocalDateTime.now();
    }
}
