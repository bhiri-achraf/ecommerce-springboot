CREATE TABLE product (
                         id             integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                         created_at     timestamptz NOT NULL DEFAULT now(),
                         updated_at     timestamptz NOT NULL DEFAULT now(),
                         category_id    integer NOT NULL REFERENCES category (id),
                         label          varchar(255) NOT NULL,
                         slug           varchar(255) NOT NULL UNIQUE,
                         summary        varchar(255),
                         description    text,
                         specifications jsonb,
                         brand          varchar(255),
                         status         varchar(20) NOT NULL DEFAULT 'DRAFT'
                             CHECK (status IN ('DRAFT', 'ACTIVE', 'ARCHIVED')),
                         unit_id        integer REFERENCES unit (id),
                         sale_unit_id   integer REFERENCES unit (id),
                         min_order_qty  integer NOT NULL DEFAULT 1 CHECK (min_order_qty >= 1)
);

CREATE INDEX idx_product_category_id ON product (category_id);
CREATE INDEX idx_product_status ON product (status);