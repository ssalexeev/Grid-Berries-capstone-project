CREATE TABLE promotions
(
    id                    BIGSERIAL PRIMARY KEY,
    code                  VARCHAR(64) UNIQUE,                     -- NULL allowed for automatic promos
    name                  VARCHAR(150)   NOT NULL,
    description           TEXT,
    discount_type         VARCHAR(32)    NOT NULL                 -- PERCENTAGE, FIXED_AMOUNT, FREE_DELIVERY
        CHECK (discount_type IN ('PERCENTAGE', 'FIXED_AMOUNT', 'FREE_DELIVERY')),
    discount_value        NUMERIC(12, 2) NOT NULL
        CHECK (discount_value >= 0),
    scope                 VARCHAR(32)    NOT NULL                 -- PLATFORM, SELLER, CATEGORY, PRODUCT
        CHECK (scope IN ('PLATFORM', 'SELLER', 'CATEGORY', 'PRODUCT')),
    target_id             BIGINT,                                 -- SellerProfile.id, Category.id, or Product.id (NULL if PLATFORM)
    min_order_amount      NUMERIC(12, 2)          DEFAULT 0.00
        CHECK (min_order_amount >= 0),
    starts_at             TIMESTAMP      NOT NULL,
    ends_at               TIMESTAMP      NOT NULL,
    max_total_redemptions INTEGER                                 -- NULL = unlimited
        CHECK (max_total_redemptions IS NULL OR max_total_redemptions > 0),
    max_uses_per_user     INTEGER                                 -- NULL = unlimited
        CHECK (max_uses_per_user IS NULL OR max_uses_per_user > 0),
    status                VARCHAR(24)    NOT NULL DEFAULT 'DRAFT' -- DRAFT, ACTIVE, PAUSED, EXPIRED
        CHECK (status IN ('DRAFT', 'ACTIVE', 'PAUSED', 'EXPIRED')),
    created_by_user_id    BIGINT         NOT NULL,                -- Seller or Admin User.id
    created_at            TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at            TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_promotion_dates CHECK (ends_at > starts_at),
    CONSTRAINT chk_percentage_limit CHECK (
        discount_type <> 'PERCENTAGE' OR (discount_value > 0 AND discount_value <= 100)
        ),
    CONSTRAINT chk_scope_target CHECK (
        (scope = 'PLATFORM' AND target_id IS NULL) OR
        (scope <> 'PLATFORM' AND target_id IS NOT NULL)
        )
);

-- Indexes for fast checkout evaluation & catalog lookups
CREATE INDEX idx_promotions_code_active ON promotions (code) WHERE status = 'ACTIVE';
CREATE INDEX idx_promotions_scope_target ON promotions (scope, target_id, status);
CREATE INDEX idx_promotions_active_window ON promotions (status, starts_at, ends_at);