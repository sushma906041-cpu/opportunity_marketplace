
-- =====================================================
-- V8: Category, Opportunity, Proposal and Cart Modules
-- =====================================================


-- =====================================================
-- 1. CATEGORIES
-- =====================================================

CREATE TABLE categories (
                            id BIGSERIAL PRIMARY KEY,

                            website_id BIGINT NOT NULL,

                            name VARCHAR(100) NOT NULL,
                            slug VARCHAR(120) NOT NULL,
                            description VARCHAR(500),

                            created_by BIGINT NOT NULL,

                            status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

                            reviewed_by BIGINT,
                            reviewed_at TIMESTAMP,

                            rejection_reason VARCHAR(500),

                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                            CONSTRAINT uk_category_website_slug
                                UNIQUE (website_id, slug),

                            CONSTRAINT fk_category_website
                                FOREIGN KEY (website_id) REFERENCES websites(id),

                            CONSTRAINT fk_category_created_by
                                FOREIGN KEY (created_by) REFERENCES users(id),

                            CONSTRAINT fk_category_reviewed_by
                                FOREIGN KEY (reviewed_by) REFERENCES users(id),

                            CONSTRAINT chk_category_status
                                CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED', 'INACTIVE'))
);

CREATE INDEX idx_category_website
    ON categories(website_id);

CREATE INDEX idx_category_website_status
    ON categories(website_id, status);


-- =====================================================
-- 2. OPPORTUNITIES
-- =====================================================

CREATE TABLE opportunities (
                               id BIGSERIAL PRIMARY KEY,

                               website_id BIGINT NOT NULL,
                               created_by BIGINT NOT NULL,
                               category_id BIGINT NOT NULL,

                               title VARCHAR(180) NOT NULL,
                               slug VARCHAR(200) NOT NULL,

                               short_description VARCHAR(500),
                               detailed_description TEXT,

                               opportunity_type VARCHAR(100),
                               technology_information TEXT,

                               country VARCHAR(100),
                               territory VARCHAR(150),
                               industry VARCHAR(150),

                               project_description TEXT,
                               commercial_structure TEXT,

                               indicative_value NUMERIC(19, 2),
                               currency VARCHAR(3),

                               status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
                               publication_mode VARCHAR(30),

                               reviewed_by BIGINT,
                               reviewed_at TIMESTAMP,

                               rejection_reason VARCHAR(1000),
                               suspension_reason VARCHAR(1000),

                               published_at TIMESTAMP,

                               created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                               CONSTRAINT uk_opportunity_website_slug
                                   UNIQUE (website_id, slug),

                               CONSTRAINT fk_opportunity_website
                                   FOREIGN KEY (website_id) REFERENCES websites(id),

                               CONSTRAINT fk_opportunity_created_by
                                   FOREIGN KEY (created_by) REFERENCES users(id),

                               CONSTRAINT fk_opportunity_category
                                   FOREIGN KEY (category_id) REFERENCES categories(id),

                               CONSTRAINT fk_opportunity_reviewed_by
                                   FOREIGN KEY (reviewed_by) REFERENCES users(id),

                               CONSTRAINT chk_opportunity_status
                                   CHECK (
                                       status IN (
                                                  'DRAFT',
                                                  'PENDING_APPROVAL',
                                                  'PUBLISHED',
                                                  'REJECTED',
                                                  'SUSPENDED',
                                                  'CLOSED'
                                           )
                                       ),

                               CONSTRAINT chk_opportunity_publication_mode
                                   CHECK (
                                       publication_mode IS NULL
                                           OR publication_mode IN ('DIRECT', 'ADMIN_APPROVAL')
                                       )
);

CREATE INDEX idx_opportunity_website
    ON opportunities(website_id);

CREATE INDEX idx_opportunity_creator
    ON opportunities(website_id, created_by);

CREATE INDEX idx_opportunity_category
    ON opportunities(website_id, category_id);

CREATE INDEX idx_opportunity_status
    ON opportunities(website_id, status);


-- =====================================================
-- 3. OPPORTUNITY PROPOSALS
-- =====================================================

CREATE TABLE opportunity_proposals (
                                       id BIGSERIAL PRIMARY KEY,

                                       website_id BIGINT NOT NULL,
                                       opportunity_id BIGINT NOT NULL,
                                       submitted_by BIGINT NOT NULL,

                                       title VARCHAR(180) NOT NULL,

                                       cover_message TEXT,
                                       proposed_solution TEXT NOT NULL,
                                       approach TEXT,
                                       deliverables TEXT,

                                       timeline VARCHAR(150),

                                       proposed_budget NUMERIC(19, 2),
                                       currency VARCHAR(3),

                                       status VARCHAR(30) NOT NULL DEFAULT 'SUBMITTED',

                                       reviewed_by BIGINT,
                                       reviewed_at TIMESTAMP,

                                       response_message TEXT,

                                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                       updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                       CONSTRAINT uk_proposal_website_opportunity_user
                                           UNIQUE (website_id, opportunity_id, submitted_by),

                                       CONSTRAINT fk_proposal_website
                                           FOREIGN KEY (website_id) REFERENCES websites(id),

                                       CONSTRAINT fk_proposal_opportunity
                                           FOREIGN KEY (opportunity_id) REFERENCES opportunities(id),

                                       CONSTRAINT fk_proposal_submitted_by
                                           FOREIGN KEY (submitted_by) REFERENCES users(id),

                                       CONSTRAINT fk_proposal_reviewed_by
                                           FOREIGN KEY (reviewed_by) REFERENCES users(id)
);

CREATE INDEX idx_proposal_website
    ON opportunity_proposals(website_id);

CREATE INDEX idx_proposal_opportunity
    ON opportunity_proposals(website_id, opportunity_id);

CREATE INDEX idx_proposal_submitter
    ON opportunity_proposals(website_id, submitted_by);

CREATE INDEX idx_proposal_status
    ON opportunity_proposals(website_id, status);


-- =====================================================
-- 4. CARTS
-- =====================================================

CREATE TABLE carts (
                       id BIGSERIAL PRIMARY KEY,

                       website_id BIGINT NOT NULL,
                       user_id BIGINT NOT NULL,

                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                       CONSTRAINT uk_cart_website_user
                           UNIQUE (website_id, user_id),

                       CONSTRAINT fk_cart_website
                           FOREIGN KEY (website_id) REFERENCES websites(id),

                       CONSTRAINT fk_cart_user
                           FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE INDEX idx_cart_website
    ON carts(website_id);

CREATE INDEX idx_cart_user
    ON carts(user_id);


-- =====================================================
-- 5. CART ITEMS
-- =====================================================

CREATE TABLE cart_items (
                            id BIGSERIAL PRIMARY KEY,

                            cart_id BIGINT NOT NULL,
                            opportunity_id BIGINT NOT NULL,

                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                            CONSTRAINT uk_cart_item_opportunity
                                UNIQUE (cart_id, opportunity_id),

                            CONSTRAINT fk_cart_item_cart
                                FOREIGN KEY (cart_id) REFERENCES carts(id)
                                    ON DELETE CASCADE,

                            CONSTRAINT fk_cart_item_opportunity
                                FOREIGN KEY (opportunity_id) REFERENCES opportunities(id)
);

CREATE INDEX idx_cart_item_cart
    ON cart_items(cart_id);

CREATE INDEX idx_cart_item_opportunity
    ON cart_items(opportunity_id);
