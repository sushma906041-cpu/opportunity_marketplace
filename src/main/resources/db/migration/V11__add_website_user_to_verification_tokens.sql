ALTER TABLE verification_tokens
    ADD COLUMN website_user_id BIGINT;

ALTER TABLE verification_tokens
    ADD CONSTRAINT fk_verification_website_user
        FOREIGN KEY (website_user_id)
            REFERENCES website_users(id);

CREATE INDEX idx_verification_website_user
    ON verification_tokens(website_user_id);