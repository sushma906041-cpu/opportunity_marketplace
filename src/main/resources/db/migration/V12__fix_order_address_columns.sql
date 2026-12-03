
-- Rename recipient_name to match the Java entity field fullName.
ALTER TABLE order_addresses
    RENAME COLUMN recipient_name TO full_name;

-- Match the entity's non-null state requirement.
-- Execute this only after confirming there are no NULL state values.
ALTER TABLE order_addresses
    ALTER COLUMN state SET NOT NULL;
