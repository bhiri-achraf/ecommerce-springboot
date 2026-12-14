CREATE TABLE orders (
                        id                 integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                        created_at         timestamptz NOT NULL DEFAULT now(),
                        updated_at         timestamptz NOT NULL DEFAULT now(),
                        reference          varchar(50) NOT NULL UNIQUE,
                        user_id            integer REFERENCES users (id) ON DELETE SET NULL,
                        customer_email     varchar(255) NOT NULL,
                        status             varchar(20) NOT NULL DEFAULT 'PENDING'
                            CHECK (status IN ('PENDING', 'CONFIRMED', 'PREPARING', 'SHIPPED', 'DELIVERED', 'CANCELLED', 'REFUNDED', 'RETURNED')),
                        is_preorder        boolean NOT NULL DEFAULT false,
                        coupon_code        varchar(50),
                        subtotal_ht        bigint NOT NULL CHECK (subtotal_ht >= 0),
                        tva_total          bigint NOT NULL CHECK (tva_total >= 0),
                        discount_total     bigint NOT NULL DEFAULT 0 CHECK (discount_total >= 0),
                        shipping_price     bigint NOT NULL CHECK (shipping_price >= 0),
                        grand_total        bigint NOT NULL CHECK (grand_total >= 0),
                        shipping_method_id integer REFERENCES shipping_method (id) ON DELETE SET NULL,
                        ship_full_name     varchar(255) NOT NULL,
                        ship_phone         varchar(255) NOT NULL,
                        ship_line1         varchar(255) NOT NULL,
                        ship_line2         varchar(255),
                        ship_city          varchar(255) NOT NULL,
                        ship_governorate   varchar(255) NOT NULL,
                        ship_zip_code      varchar(255) NOT NULL,
                        ship_country       varchar(255) NOT NULL,
                        expected_delivery  timestamptz,
                        delivered_at       timestamptz
);

CREATE INDEX idx_orders_user_id ON orders (user_id);
CREATE INDEX idx_orders_status ON orders (status);

CREATE TABLE order_item (
                            id             integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                            created_at     timestamptz NOT NULL DEFAULT now(),
                            updated_at     timestamptz NOT NULL DEFAULT now(),
                            order_id       integer NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
                            sku_id         integer REFERENCES sku (id) ON DELETE SET NULL,
                            label          varchar(255) NOT NULL,
                            sku_code       varchar(255) NOT NULL,
                            options_text   varchar(255),
                            image_url      varchar(255),
                            unit_price_ht  bigint NOT NULL CHECK (unit_price_ht >= 0),
                            tva_rate       numeric(5, 2) NOT NULL,
                            discount_rate  numeric(5, 2),
                            quantity       integer NOT NULL CHECK (quantity > 0),
                            line_total_ttc bigint NOT NULL CHECK (line_total_ttc >= 0)
);

CREATE INDEX idx_order_item_order_id ON order_item (order_id);
CREATE INDEX idx_order_item_sku_id ON order_item (sku_id);