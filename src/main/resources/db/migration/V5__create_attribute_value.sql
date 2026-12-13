CREATE TABLE attribute_value (
                                 id           integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                 created_at   timestamptz NOT NULL DEFAULT now(),
                                 updated_at   timestamptz NOT NULL DEFAULT now(),
                                 attribute_id integer NOT NULL REFERENCES attribute (id) ON DELETE CASCADE,
                                 label        varchar(255) NOT NULL,
                                 color_code   varchar(7),
                                 position     integer NOT NULL DEFAULT 0,
                                 UNIQUE (attribute_id, label)
);