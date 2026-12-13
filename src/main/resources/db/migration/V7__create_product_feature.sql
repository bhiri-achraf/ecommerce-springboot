CREATE TABLE product_feature (
                                 id          integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                 created_at  timestamptz NOT NULL DEFAULT now(),
                                 updated_at  timestamptz NOT NULL DEFAULT now(),
                                 product_id  integer NOT NULL REFERENCES product (id) ON DELETE CASCADE,
                                 title       varchar(255) NOT NULL,
                                 description varchar(255),
                                 position    integer NOT NULL DEFAULT 0
);

CREATE INDEX idx_product_feature_product_id ON product_feature (product_id);