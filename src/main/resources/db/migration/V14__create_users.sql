CREATE TABLE users (
                       id                integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                       created_at        timestamptz NOT NULL DEFAULT now(),
                       updated_at        timestamptz NOT NULL DEFAULT now(),
                       email             varchar(255) NOT NULL UNIQUE,
                       email_verified_at timestamptz,
                       username          varchar(255) NOT NULL,
                       phone_number      varchar(255),
                       user_type         varchar(20) NOT NULL DEFAULT 'PERSON'
                           CHECK (user_type IN ('PERSON', 'COMPANY')),
                       company_ref       varchar(255),
                       user_role         varchar(20) NOT NULL DEFAULT 'CLIENT'
                           CHECK (user_role IN ('SUPERADMIN', 'ADMIN', 'CLIENT')),
                       avatar_url        varchar(2000),
                       active            boolean NOT NULL DEFAULT true
);