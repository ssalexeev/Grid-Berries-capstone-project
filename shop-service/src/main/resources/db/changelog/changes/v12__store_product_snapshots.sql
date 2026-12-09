ALTER TABLE cart_item
    ADD COLUMN IF NOT EXISTS product_title varchar(255),
    ADD COLUMN IF NOT EXISTS product_price decimal(10, 2),
    ADD COLUMN IF NOT EXISTS product_image_url varchar(255);

ALTER TABLE order_item
    ADD COLUMN IF NOT EXISTS product_title varchar(255),
    ADD COLUMN IF NOT EXISTS seller_profile_id bigint;
