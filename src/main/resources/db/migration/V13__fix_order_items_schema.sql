-- Add product image snapshot
ALTER TABLE order_items
    ADD COLUMN product_image VARCHAR(500);

-- Match Java entity productSku length
ALTER TABLE order_items
ALTER COLUMN product_sku TYPE VARCHAR(80);

-- Rename total_price to subtotal
ALTER TABLE order_items
    RENAME COLUMN total_price TO subtotal;