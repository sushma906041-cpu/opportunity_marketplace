
-- =====================================================
-- V10: CART, ORDER AND PRODUCT REVIEW TABLES
-- =====================================================

-- =====================================================
-- 1. CARTS
-- =====================================================

CREATE TABLE carts (
                       id BIGSERIAL PRIMARY KEY,
                       user_id BIGINT NOT NULL,
                       store_id BIGINT NOT NULL,

                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                       CONSTRAINT fk_cart_user
                           FOREIGN KEY (user_id) REFERENCES users(id),

                       CONSTRAINT fk_cart_store
                           FOREIGN KEY (store_id) REFERENCES store(id),

                       CONSTRAINT uk_cart_user_store
                           UNIQUE (user_id, store_id)
);

CREATE INDEX idx_cart_store ON carts(store_id);
CREATE INDEX idx_cart_user ON carts(user_id);


-- =====================================================
-- 2. CART ITEMS
-- =====================================================

CREATE TABLE cart_items (
                            id BIGSERIAL PRIMARY KEY,
                            cart_id BIGINT NOT NULL,
                            product_id BIGINT NOT NULL,
                            quantity INTEGER NOT NULL,

                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                            CONSTRAINT fk_cart_item_cart
                                FOREIGN KEY (cart_id) REFERENCES carts(id) ON DELETE CASCADE,

                            CONSTRAINT fk_cart_item_product
                                FOREIGN KEY (product_id) REFERENCES products(id),

                            CONSTRAINT uk_cart_item_product
                                UNIQUE (cart_id, product_id),

                            CONSTRAINT chk_cart_item_quantity
                                CHECK (quantity > 0)
);

CREATE INDEX idx_cart_item_cart ON cart_items(cart_id);
CREATE INDEX idx_cart_item_product ON cart_items(product_id);


-- =====================================================
-- 3. ORDERS
-- =====================================================

CREATE TABLE orders (
                        id BIGSERIAL PRIMARY KEY,

                        order_number VARCHAR(40) NOT NULL,

                        store_id BIGINT NOT NULL,
                        customer_id BIGINT NOT NULL,

                        order_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
                        payment_method VARCHAR(20) NOT NULL,
                        payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

                        subtotal NUMERIC(12,2) NOT NULL DEFAULT 0,
                        discount NUMERIC(12,2) NOT NULL DEFAULT 0,
                        shipping_charge NUMERIC(12,2) NOT NULL DEFAULT 0,
                        tax NUMERIC(12,2) NOT NULL DEFAULT 0,
                        total_amount NUMERIC(12,2) NOT NULL DEFAULT 0,

                        notes VARCHAR(1000),

                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                        CONSTRAINT fk_order_store
                            FOREIGN KEY (store_id) REFERENCES store(id),

                        CONSTRAINT fk_order_customer
                            FOREIGN KEY (customer_id) REFERENCES users(id),

                        CONSTRAINT uk_order_store_number
                            UNIQUE (store_id, order_number),

                        CONSTRAINT chk_order_amounts
                            CHECK (
                                subtotal >= 0 AND
                                discount >= 0 AND
                                shipping_charge >= 0 AND
                                tax >= 0 AND
                                total_amount >= 0
                                )
);

CREATE INDEX idx_order_store ON orders(store_id);
CREATE INDEX idx_order_customer ON orders(customer_id);
CREATE INDEX idx_order_status ON orders(order_status);
CREATE INDEX idx_order_payment_status ON orders(payment_status);
CREATE INDEX idx_order_created_at ON orders(created_at);


-- =====================================================
-- 4. ORDER ITEMS
-- Product details are stored as snapshots.
-- =====================================================

CREATE TABLE order_items (
                             id BIGSERIAL PRIMARY KEY,

                             order_id BIGINT NOT NULL,
                             product_id BIGINT,

                             product_name VARCHAR(255) NOT NULL,
                             product_sku VARCHAR(100),

                             quantity INTEGER NOT NULL,
                             unit_price NUMERIC(12,2) NOT NULL,
                             total_price NUMERIC(12,2) NOT NULL,

                             created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                             CONSTRAINT fk_order_item_order
                                 FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,

                             CONSTRAINT fk_order_item_product
                                 FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE SET NULL,

                             CONSTRAINT chk_order_item_quantity
                                 CHECK (quantity > 0),

                             CONSTRAINT chk_order_item_price
                                 CHECK (unit_price >= 0 AND total_price >= 0)
);

CREATE INDEX idx_order_item_order ON order_items(order_id);
CREATE INDEX idx_order_item_product ON order_items(product_id);


-- =====================================================
-- 5. ORDER SHIPPING ADDRESS
-- =====================================================

CREATE TABLE order_addresses (
                                 id BIGSERIAL PRIMARY KEY,

                                 order_id BIGINT NOT NULL UNIQUE,

                                 recipient_name VARCHAR(150) NOT NULL,
                                 phone VARCHAR(30) NOT NULL,

                                 address_line1 VARCHAR(255) NOT NULL,
                                 address_line2 VARCHAR(255),

                                 city VARCHAR(100) NOT NULL,
                                 state VARCHAR(100),
                                 postal_code VARCHAR(20) NOT NULL,
                                 country VARCHAR(100) NOT NULL,

                                 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                 CONSTRAINT fk_order_address_order
                                     FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
);


-- =====================================================
-- 6. ORDER STATUS HISTORY
-- =====================================================

CREATE TABLE order_status_history (
                                      id BIGSERIAL PRIMARY KEY,

                                      order_id BIGINT NOT NULL,

                                      previous_status VARCHAR(30),
                                      new_status VARCHAR(30) NOT NULL,

                                      note VARCHAR(500),

                                      changed_by BIGINT,

                                      created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                      CONSTRAINT fk_order_history_order
                                          FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,

                                      CONSTRAINT fk_order_history_user
                                          FOREIGN KEY (changed_by) REFERENCES users(id) ON DELETE SET NULL
);

CREATE INDEX idx_order_history_order ON order_status_history(order_id);
CREATE INDEX idx_order_history_created_at ON order_status_history(created_at);


-- =====================================================
-- 7. PRODUCT REVIEWS
-- =====================================================

CREATE TABLE product_reviews (
                                 id BIGSERIAL PRIMARY KEY,

                                 store_id BIGINT NOT NULL,
                                 product_id BIGINT NOT NULL,
                                 customer_id BIGINT NOT NULL,

                                 rating INTEGER NOT NULL,

                                 title VARCHAR(150),
                                 comment VARCHAR(2000) NOT NULL,

                                 status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

                                 verified_purchase BOOLEAN NOT NULL DEFAULT FALSE,

                                 moderation_note VARCHAR(500),
                                 moderated_by BIGINT,

                                 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                 updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                 CONSTRAINT fk_review_store
                                     FOREIGN KEY (store_id) REFERENCES store(id),

                                 CONSTRAINT fk_review_product
                                     FOREIGN KEY (product_id) REFERENCES products(id),

                                 CONSTRAINT fk_review_customer
                                     FOREIGN KEY (customer_id) REFERENCES users(id),

                                 CONSTRAINT fk_review_moderated_by
                                     FOREIGN KEY (moderated_by) REFERENCES users(id) ON DELETE SET NULL,

                                 CONSTRAINT uk_review_customer_product
                                     UNIQUE (customer_id, product_id),

                                 CONSTRAINT chk_review_rating
                                     CHECK (rating BETWEEN 1 AND 5),

                                 CONSTRAINT chk_review_status
                                     CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED'))
);

CREATE INDEX idx_review_store ON product_reviews(store_id);
CREATE INDEX idx_review_product ON product_reviews(product_id);
CREATE INDEX idx_review_status ON product_reviews(status);
CREATE INDEX idx_review_store_status ON product_reviews(store_id, status);
CREATE INDEX idx_review_product_status ON product_reviews(product_id, status);
