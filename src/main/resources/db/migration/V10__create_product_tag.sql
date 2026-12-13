CREATE TABLE product_tag (
    product_id integer NOT NULL REFERENCES product (id) ON DELETE CASCADE,
    tag_id     integer NOT NULL REFERENCES tag (id) ON DELETE CASCADE,
    PRIMARY KEY (product_id, tag_id)
);

CREATE INDEX idx_product_tag_tag_id ON product_tag (tag_id);
