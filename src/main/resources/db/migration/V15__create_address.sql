CREATE TABLE address (
                         id              integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                         created_at      timestamptz NOT NULL DEFAULT now(),
                         updated_at      timestamptz NOT NULL DEFAULT now(),
                         user_id         integer NOT NULL REFERENCES users (id) ON DELETE CASCADE,
                         label           varchar(255),
                         full_name       varchar(255) NOT NULL,
                         phone           varchar(255) NOT NULL,
                         line1           varchar(255) NOT NULL,
                         line2           varchar(255),
                         city            varchar(255) NOT NULL,
                         governorate     varchar(255) NOT NULL,
                         zip_code        varchar(20) NOT NULL,
                         country         varchar(2) NOT NULL DEFAULT 'TN',
                         default_address boolean NOT NULL DEFAULT false
);

CREATE INDEX idx_address_user_id ON address (user_id);