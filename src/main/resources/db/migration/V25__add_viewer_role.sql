-- VIEWER: a read-only account for the public demo of the back office
ALTER TABLE users DROP CONSTRAINT users_user_role_check;
ALTER TABLE users ADD CONSTRAINT users_user_role_check
    CHECK (user_role IN ('SUPERADMIN', 'ADMIN', 'VIEWER', 'CLIENT'));
