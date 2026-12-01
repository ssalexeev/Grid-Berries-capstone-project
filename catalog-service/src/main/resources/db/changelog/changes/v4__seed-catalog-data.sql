INSERT INTO category (id, parent_category_id, name, description)
VALUES
    (1, NULL, 'Electronics', 'Devices and electronic accessories'),
    (2, 1, 'Audio', 'Headphones, speakers, and audio equipment'),
    (3, NULL, 'Home and Office', 'Useful items for home and office');

INSERT INTO product (
    id, seller_profile_id, title, description, price, stock_quantity, image_url, status
)
VALUES
    (1001, 1, 'Wireless Headphones', 'Bluetooth over-ear headphones', 79.99, 20,
     'https://example.test/images/wireless-headphones.jpg', 'ACTIVE'),
    (1002, 1, 'Portable Speaker', 'Compact Bluetooth speaker', 49.99, 15,
     'https://example.test/images/portable-speaker.jpg', 'ACTIVE'),
    (1003, 1, 'Desk Lamp', 'Adjustable LED desk lamp', 34.99, 12,
     'https://example.test/images/desk-lamp.jpg', 'ACTIVE');

INSERT INTO product_category (product_id, category_id)
VALUES
    (1001, 2),
    (1002, 2),
    (1003, 3);

SELECT setval('category_id_seq', (SELECT MAX(id) FROM category), true);
SELECT setval('product_id_seq', (SELECT MAX(id) + 50 FROM product), true);
