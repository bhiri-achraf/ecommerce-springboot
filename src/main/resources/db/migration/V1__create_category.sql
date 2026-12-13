CREATE TABLE category (
                          id         integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                          created_at timestamptz NOT NULL DEFAULT now(),
                          updated_at timestamptz NOT NULL DEFAULT now(),
                          parent_id  integer REFERENCES category (id),
                          label      varchar(255) NOT NULL,
                          slug       varchar(255) NOT NULL UNIQUE,
                          position   integer NOT NULL DEFAULT 0,
                          visible    boolean NOT NULL DEFAULT true
);

CREATE INDEX idx_category_parent_id ON category (parent_id);