CREATE TABLE stock_movement (
    id         integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    sku_id     integer NOT NULL REFERENCES sku (id),
    quantity   integer NOT NULL CHECK (quantity <> 0),
    reason     varchar(20) NOT NULL
        CHECK (reason IN ('RESTOCK', 'SALE', 'RETURN', 'ADJUSTMENT', 'CANCELLATION')),
    order_id   integer REFERENCES orders (id) ON DELETE SET NULL,
    actor_id   integer REFERENCES users (id) ON DELETE SET NULL,
    note       varchar(255)
);

CREATE INDEX idx_stock_movement_sku_id ON stock_movement (sku_id);
CREATE INDEX idx_stock_movement_order_id ON stock_movement (order_id);

-- the SKUs that already have stock get a first line, so the history adds up to the stock
INSERT INTO stock_movement (sku_id, quantity, reason, note)
SELECT id, stock_quantity, 'ADJUSTMENT', 'Stock before the history'
FROM sku
WHERE stock_quantity > 0;
