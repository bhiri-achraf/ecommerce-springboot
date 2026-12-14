CREATE TABLE review (
    id            integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    created_at    timestamptz NOT NULL DEFAULT now(),
    updated_at    timestamptz NOT NULL DEFAULT now(),
    product_id    integer NOT NULL REFERENCES product (id) ON DELETE CASCADE,
    user_id       integer NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    order_item_id integer REFERENCES order_item (id) ON DELETE SET NULL,
    rating        integer NOT NULL CHECK (rating BETWEEN 1 AND 5),
    title         varchar(255),
    body          text,
    approved      boolean NOT NULL DEFAULT false,
    UNIQUE (product_id, user_id)
);

CREATE INDEX idx_review_user_id ON review (user_id);
CREATE INDEX idx_review_order_item_id ON review (order_item_id);
