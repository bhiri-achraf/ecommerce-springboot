CREATE TABLE order_status_event (
                                    id         integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                    created_at timestamptz NOT NULL DEFAULT now(),
                                    updated_at timestamptz NOT NULL DEFAULT now(),
                                    order_id   integer NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
                                    status     varchar(20) NOT NULL
                                        CHECK (status IN ('PENDING', 'CONFIRMED', 'PREPARING', 'SHIPPED', 'DELIVERED', 'CANCELLED', 'REFUNDED', 'RETURNED')),
                                    note       varchar(255),
                                    actor_id   integer REFERENCES users (id) ON DELETE SET NULL
);

CREATE INDEX idx_order_status_event_order_id ON order_status_event (order_id);