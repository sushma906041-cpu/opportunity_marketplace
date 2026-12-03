-- Replace previous_status and new_status with order_status
ALTER TABLE order_status_history
DROP COLUMN previous_status;

ALTER TABLE order_status_history
    RENAME COLUMN new_status TO order_status;

-- Match Java entity note length
ALTER TABLE order_status_history
ALTER COLUMN note TYPE VARCHAR(250);