CREATE TABLE unit (
    id               integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    created_at       timestamptz NOT NULL DEFAULT now(),
    updated_at       timestamptz NOT NULL DEFAULT now(),
    code             varchar(255) NOT NULL UNIQUE,
    label            varchar(255) NOT NULL,
    minimal_quantity integer
);
