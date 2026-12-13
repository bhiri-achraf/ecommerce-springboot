CREATE TABLE tag (
                     id         integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                     created_at timestamptz NOT NULL DEFAULT now(),
                     updated_at timestamptz NOT NULL DEFAULT now(),
                     label      varchar(255) NOT NULL UNIQUE,
                     slug       varchar(255) NOT NULL UNIQUE
);