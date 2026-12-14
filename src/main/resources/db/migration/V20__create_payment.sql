CREATE TABLE payment (
    id           integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    created_at   timestamptz NOT NULL DEFAULT now(),
    updated_at   timestamptz NOT NULL DEFAULT now(),
    order_id     integer NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    provider     varchar(20) NOT NULL
        CHECK (provider IN ('CASH_ON_DELIVERY', 'CARD', 'BANK_TRANSFER')),
    status       varchar(20) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN ('PENDING', 'AUTHORIZED', 'PAID', 'FAILED', 'REFUNDED')),
    amount       bigint NOT NULL CHECK (amount >= 0),
    provider_ref varchar(255)
);

CREATE INDEX idx_payment_order_id ON payment (order_id);

CREATE TABLE refund (
    id           integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    created_at   timestamptz NOT NULL DEFAULT now(),
    updated_at   timestamptz NOT NULL DEFAULT now(),
    payment_id   integer NOT NULL REFERENCES payment (id) ON DELETE CASCADE,
    amount       bigint NOT NULL CHECK (amount > 0),
    reason       varchar(255),
    status       varchar(20) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN ('PENDING', 'COMPLETED', 'FAILED')),
    provider_ref varchar(255),
    actor_id     integer REFERENCES users (id) ON DELETE SET NULL
);

CREATE INDEX idx_refund_payment_id ON refund (payment_id);
