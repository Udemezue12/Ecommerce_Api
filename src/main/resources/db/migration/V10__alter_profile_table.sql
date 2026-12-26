ALTER TABLE profiles
DROP FOREIGN KEY fk_profiles_user;

-- 1. Add the column first
ALTER TABLE profiles
    ADD COLUMN user_id BINARY(16) NOT NULL;

-- 2. Add the unique constraint in a separate statement
ALTER TABLE profiles
    ADD CONSTRAINT uk_profiles_user_id UNIQUE (user_id);

-- 3. Add the foreign key constraint
ALTER TABLE profiles
    ADD CONSTRAINT fk_profiles_user_new
        FOREIGN KEY (user_id) REFERENCES users (id)
            ON DELETE CASCADE;
