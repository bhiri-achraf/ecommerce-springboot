CREATE TABLE coupon (
    id                integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    created_at        timestamptz NOT NULL DEFAULT now(),
    updated_at        timestamptz NOT NULL DEFAULT now(),
    code              varchar(50) NOT NULL UNIQUE,
    kind              varchar(20) NOT NULL CHECK (kind IN ('PERCENT', 'FIXED_AMOUNT')),
    value             bigint NOT NULL CHECK (value > 0),
    min_subtotal      bigint CHECK (min_subtotal >= 0),
    starts_at         timestamptz,
    ends_at           timestamptz,
    max_uses          integer CHECK (max_uses > 0),
    max_uses_per_user integer NOT NULL DEFAULT 1 CHECK (max_uses_per_user > 0),
    active            boolean NOT NULL DEFAULT true,
    CHECK (kind <> 'PERCENT' OR value <= 10000),
    CHECK (ends_at > starts_at)
);

CREATE TABLE coupon_redemption (
    id         integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    coupon_id  integer NOT NULL REFERENCES coupon (id) ON DELETE CASCADE,
    order_id   integer NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    user_id    integer REFERENCES users (id) ON DELETE SET NULL,
    UNIQUE (coupon_id, order_id)
);

CREATE INDEX idx_coupon_redemption_order_id ON coupon_redemption (order_id);
CREATE INDEX idx_coupon_redemption_user_id ON coupon_redemption (user_id);
