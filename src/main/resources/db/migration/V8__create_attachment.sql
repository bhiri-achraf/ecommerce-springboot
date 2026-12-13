CREATE TABLE attachment (
                            id            integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                            created_at    timestamptz NOT NULL DEFAULT now(),
                            updated_at    timestamptz NOT NULL DEFAULT now(),
                            product_id    integer NOT NULL REFERENCES product (id) ON DELETE CASCADE,
                            label         varchar(255) NOT NULL,
                            url           varchar(2000),
                            external_link varchar(2000),
                            position      integer NOT NULL DEFAULT 0,
                            CHECK (url IS NOT NULL OR external_link IS NOT NULL)
);

CREATE INDEX idx_attachment_product_id ON attachment (product_id);