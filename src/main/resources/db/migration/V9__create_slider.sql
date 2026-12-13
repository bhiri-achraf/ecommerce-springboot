CREATE TABLE slider (
                        id          integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                        created_at  timestamptz NOT NULL DEFAULT now(),
                        updated_at  timestamptz NOT NULL DEFAULT now(),
                        title       varchar(255),
                        description varchar(255),
                        image_url   varchar(2000) NOT NULL,
                        link_url    varchar(2000),
                        position    integer NOT NULL DEFAULT 0,
                        visible     boolean NOT NULL DEFAULT true
);