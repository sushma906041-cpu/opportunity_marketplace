
-- ============================================
-- V9: Shared Media and Media Attachment Module
-- ============================================

-- 1. MEDIA TABLE
CREATE TABLE media (
                       id BIGSERIAL PRIMARY KEY,

                       website_id BIGINT NOT NULL,

                       google_drive_file_id VARCHAR(255) NOT NULL,
                       google_drive_web_view_link VARCHAR(2000),

                       original_file_name VARCHAR(255) NOT NULL,
                       content_type VARCHAR(150) NOT NULL,

                       media_type VARCHAR(20) NOT NULL,
                       visibility VARCHAR(20) NOT NULL DEFAULT 'PRIVATE',

                       file_size BIGINT NOT NULL,

                       uploaded_by BIGINT NOT NULL,
                       uploaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                       CONSTRAINT uk_media_google_drive_file
                           UNIQUE (google_drive_file_id),

                       CONSTRAINT fk_media_website
                           FOREIGN KEY (website_id)
                               REFERENCES websites(id),

                       CONSTRAINT fk_media_uploaded_by
                           FOREIGN KEY (uploaded_by)
                               REFERENCES users(id),

                       CONSTRAINT chk_media_type
                           CHECK (media_type IN ('IMAGE', 'PDF', 'VIDEO', 'OTHER')),

                       CONSTRAINT chk_media_visibility
                           CHECK (visibility IN ('PUBLIC', 'PRIVATE')),

                       CONSTRAINT chk_media_file_size
                           CHECK (file_size >= 0)
);

CREATE INDEX idx_media_website
    ON media(website_id);

CREATE INDEX idx_media_uploaded_by
    ON media(uploaded_by);

CREATE INDEX idx_media_drive_file
    ON media(google_drive_file_id);


-- ============================================
-- 2. MEDIA ATTACHMENTS TABLE
-- ============================================

CREATE TABLE media_attachments (
                                   id BIGSERIAL PRIMARY KEY,

                                   website_id BIGINT NOT NULL,
                                   media_id BIGINT NOT NULL,

                                   entity_type VARCHAR(30) NOT NULL,
                                   entity_id BIGINT NOT NULL,

                                   display_order INTEGER NOT NULL DEFAULT 0,
                                   primary_media BOOLEAN NOT NULL DEFAULT FALSE,

                                   attached_by BIGINT NOT NULL,
                                   attached_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                   CONSTRAINT uk_media_attachment_target
                                       UNIQUE (
                                               website_id,
                                               media_id,
                                               entity_type,
                                               entity_id
                                           ),

                                   CONSTRAINT fk_media_attachment_website
                                       FOREIGN KEY (website_id)
                                           REFERENCES websites(id),

                                   CONSTRAINT fk_media_attachment_media
                                       FOREIGN KEY (media_id)
                                           REFERENCES media(id),

                                   CONSTRAINT fk_media_attachment_user
                                       FOREIGN KEY (attached_by)
                                           REFERENCES users(id),

                                   CONSTRAINT chk_media_attachment_entity_type
                                       CHECK (entity_type IN ('OPPORTUNITY')),

                                   CONSTRAINT chk_media_attachment_display_order
                                       CHECK (display_order >= 0)
);

CREATE INDEX idx_media_attachment_target
    ON media_attachments (
                          website_id,
                          entity_type,
                          entity_id
        );

CREATE INDEX idx_media_attachment_media
    ON media_attachments(media_id);

CREATE INDEX idx_media_attachment_website
    ON media_attachments(website_id);
