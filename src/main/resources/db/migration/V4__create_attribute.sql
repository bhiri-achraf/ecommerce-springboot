CREATE TABLE attribute (
                           id         integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                           created_at timestamptz NOT NULL DEFAULT now(),
                           updated_at timestamptz NOT NULL DEFAULT now(),
                           name       varchar(255) NOT NULL UNIQUE,
                           kind       varchar(20) NOT NULL DEFAULT 'DROPDOWN'
                               CHECK (kind IN ('DROPDOWN', 'COLOR', 'TEXT', 'INTERVAL')),
                           position   integer NOT NULL DEFAULT 0,
                           visible    boolean NOT NULL DEFAULT true
);