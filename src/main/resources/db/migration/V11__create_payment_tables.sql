
-- =====================================================
-- V11: STORE PAYMENT CONFIGURATION AND PAYMENTS
-- =====================================================

-- =====================================================
-- 1. STORE PAYMENT CONFIGURATION
-- Each store has its own payment settings.
-- =====================================================

CREATE TABLE store_payment_configs (
                                       id BIGSERIAL PRIMARY KEY,

                                       store_id BIGINT NOT NULL UNIQUE,

                                       cod_enabled BOOLEAN NOT NULL DEFAULT TRUE,

                                       manual_payment_enabled BOOLEAN NOT NULL DEFAULT FALSE,

                                       manual_payment_instructions VARCHAR(1000),

                                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                       updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                       CONSTRAINT fk_store_payment_config_store
                                           FOREIGN KEY (store_id)
                                               REFERENCES store(id)
                                               ON DELETE CASCADE
);

CREATE INDEX idx_store_payment_configs_store_id
    ON store_payment_configs(store_id);


-- =====================================================
-- 2. PAYMENTS
-- One payment record per order in the current design.
-- =====================================================

CREATE TABLE payments (
                          id BIGSERIAL PRIMARY KEY,

                          order_id BIGINT NOT NULL UNIQUE,

                          payment_method VARCHAR(20) NOT NULL,

                          payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

                          amount NUMERIC(12,2) NOT NULL,

                          created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                          CONSTRAINT fk_payment_order
                              FOREIGN KEY (order_id)
                                  REFERENCES orders(id)
                                  ON DELETE CASCADE,

                          CONSTRAINT chk_payment_amount
                              CHECK (amount >= 0)
);

CREATE INDEX idx_payments_order_id
    ON payments(order_id);
