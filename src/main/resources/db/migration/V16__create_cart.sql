CREATE TABLE cart (
                      id            integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                      created_at    timestamptz NOT NULL DEFAULT now(),
                      updated_at    timestamptz NOT NULL DEFAULT now(),
                      user_id       integer UNIQUE REFERENCES users (id) ON DELETE CASCADE,
                      session_token varchar(255) UNIQUE,
                      expires_at    timestamptz,
                      CHECK (user_id IS NOT NULL OR session_token IS NOT NULL)
);

CREATE TABLE cart_item (
                           id         integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                           created_at timestamptz NOT NULL DEFAULT now(),
                           updated_at timestamptz NOT NULL DEFAULT now(),
                           cart_id    integer NOT NULL REFERENCES cart (id) ON DELETE CASCADE,
                           sku_id     integer NOT NULL REFERENCES sku (id) ON DELETE CASCADE,
                           quantity   integer NOT NULL DEFAULT 1 CHECK (quantity > 0),
                           UNIQUE (cart_id, sku_id)
);

CREATE INDEX idx_cart_item_sku_id ON cart_item (sku_id);