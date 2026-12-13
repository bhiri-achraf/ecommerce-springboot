CREATE TABLE sku (
    id             integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    created_at     timestamptz NOT NULL DEFAULT now(),
    updated_at     timestamptz NOT NULL DEFAULT now(),
    product_id     integer NOT NULL REFERENCES product (id) ON DELETE CASCADE,
    code           varchar(255) NOT NULL UNIQUE,
    barcode        varchar(255),
    price_ht       bigint NOT NULL CHECK (price_ht >= 0),
    tva_rate       numeric(5, 2) NOT NULL DEFAULT 19 CHECK (tva_rate BETWEEN 0 AND 100),
    discount_rate  numeric(5, 2) CHECK (discount_rate BETWEEN 0 AND 100),
    stock_quantity integer NOT NULL DEFAULT 0 CHECK (stock_quantity >= 0),
    availability   varchar(20) NOT NULL DEFAULT 'IN_STOCK'
        CHECK (availability IN ('IN_STOCK', 'OUT_OF_STOCK', 'IN_ARRIVAL', 'MADE_TO_ORDER', 'PRE_ORDER')),
    allow_order    boolean NOT NULL DEFAULT true,
    preorder_start timestamptz,
    preorder_end   timestamptz,
    weight_grams   integer,
    active         boolean NOT NULL DEFAULT true
);

CREATE INDEX idx_sku_product_id ON sku (product_id);

-- which values make this SKU, e.g. Red + 42
CREATE TABLE sku_attribute_value (
    sku_id             integer NOT NULL REFERENCES sku (id) ON DELETE CASCADE,
    attribute_value_id integer NOT NULL REFERENCES attribute_value (id) ON DELETE CASCADE,
    PRIMARY KEY (sku_id, attribute_value_id)
);

CREATE INDEX idx_sku_attribute_value_value_id ON sku_attribute_value (attribute_value_id);
