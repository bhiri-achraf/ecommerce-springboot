CREATE TABLE media (
    id                 integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    created_at         timestamptz NOT NULL DEFAULT now(),
    updated_at         timestamptz NOT NULL DEFAULT now(),
    kind               varchar(20) NOT NULL DEFAULT 'IMAGE' CHECK (kind IN ('IMAGE', 'PDF')),
    url                varchar(2000) NOT NULL,
    alt                varchar(255),
    position           integer NOT NULL DEFAULT 0,
    product_id         integer REFERENCES product (id) ON DELETE CASCADE,
    attribute_value_id integer REFERENCES attribute_value (id) ON DELETE CASCADE,
    category_id        integer REFERENCES category (id) ON DELETE CASCADE,
    -- exactly one owner
    CHECK (num_nonnulls(product_id, attribute_value_id, category_id) = 1)
);

CREATE INDEX idx_media_product_id ON media (product_id);
CREATE INDEX idx_media_attribute_value_id ON media (attribute_value_id);
CREATE INDEX idx_media_category_id ON media (category_id);
