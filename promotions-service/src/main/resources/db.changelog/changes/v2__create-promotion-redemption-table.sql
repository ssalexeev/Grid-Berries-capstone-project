CREATE TABLE promotion_redemptions
(
    id              BIGSERIAL PRIMARY KEY,
    promotion_id    BIGINT         NOT NULL REFERENCES promotions (id) ON DELETE RESTRICT,
    user_id         BIGINT         NOT NULL,                   -- References User.id in Primary Service
    order_id        BIGINT         NOT NULL,                   -- References Order.id in Primary Service
    idempotency_key VARCHAR(128)   NOT NULL UNIQUE,            -- Prevents duplicate reservations on retries
    discount_amount NUMERIC(12, 2) NOT NULL
        CHECK (discount_amount >= 0),
    status          VARCHAR(24)    NOT NULL DEFAULT 'RESERVED' -- RESERVED, CONFIRMED, RELEASED
        CHECK (status IN ('RESERVED', 'CONFIRMED', 'RELEASED')),
    redeemed_at     TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Prevent applying the exact same promotion twice to the same order
    CONSTRAINT uq_redemption_order_promo UNIQUE (order_id, promotion_id)
);

-- Indexes for enforcing usage limits (total & per-user) and order status updates
CREATE INDEX idx_redemptions_promo_status ON promotion_redemptions (promotion_id, status);
CREATE INDEX idx_redemptions_promo_user_status ON promotion_redemptions (promotion_id, user_id, status);
CREATE INDEX idx_redemptions_order_id ON promotion_redemptions (order_id);