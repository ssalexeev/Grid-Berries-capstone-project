-- Local development accounts all use the password: ChangeMe123!
INSERT INTO "user" (id, email, password_hash, role, is_active)
VALUES
    (1, 'admin@example.test', '$2y$10$s5aU03CbS70OPq6NQA2O4u9zh6mwRC/qnnJNNUPcmhP249bDTbk8S', 'ADMIN', TRUE),
    (2, 'seller@example.test', '$2y$10$s5aU03CbS70OPq6NQA2O4u9zh6mwRC/qnnJNNUPcmhP249bDTbk8S', 'SELLER', TRUE),
    (3, 'buyer@example.test', '$2y$10$s5aU03CbS70OPq6NQA2O4u9zh6mwRC/qnnJNNUPcmhP249bDTbk8S', 'BUYER', TRUE);

INSERT INTO seller_profile (id, user_id, store_name, store_description, contact_info)
VALUES (1, 2, 'Demo Store', 'Seed seller profile for local development', 'seller@example.test');

INSERT INTO cart (id, user_id, total_amount)
VALUES (1, 3, 79.99);

INSERT INTO cart_item (
    id, cart_id, product_id, quantity, product_title, product_price, product_image_url
)
VALUES (
    1, 1, 1001, 1, 'Wireless Headphones', 79.99,
    'https://example.test/images/wireless-headphones.jpg'
);

SELECT setval('user_id_seq', (SELECT MAX(id) + 50 FROM "user"), true);
SELECT setval('seller_profile_id_seq', (SELECT MAX(id) + 50 FROM seller_profile), true);
SELECT setval('cart_id_seq', (SELECT MAX(id) + 50 FROM cart), true);
SELECT setval('cart_item_id_seq', (SELECT MAX(id) + 50 FROM cart_item), true);
