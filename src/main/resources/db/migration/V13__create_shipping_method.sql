CREATE TABLE shipping_method (
                                 id         integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                 created_at timestamptz NOT NULL DEFAULT now(),
                                 updated_at timestamptz NOT NULL DEFAULT now(),
                                 label      varchar(255) NOT NULL,
                                 price      bigint NOT NULL CHECK (price >= 0),
                                 free_above bigint CHECK (free_above >= 0),
                                 active     boolean NOT NULL DEFAULT true
);