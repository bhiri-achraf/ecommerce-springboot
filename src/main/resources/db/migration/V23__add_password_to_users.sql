ALTER TABLE users ADD COLUMN password_hash varchar(255);

-- Ali@x.com and ali@x.com must be the same account
UPDATE users SET email = lower(email);