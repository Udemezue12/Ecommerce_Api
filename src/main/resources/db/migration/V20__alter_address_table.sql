-- 1. Add the generated column as VIRTUAL instead of STORED
ALTER TABLE addresses
    ADD COLUMN default_user_id BINARY(16)
        GENERATED ALWAYS AS (
            IF(is_default = TRUE, user_id, NULL)
        ) VIRTUAL;

-- 2. Add the unique index in a separate statement
ALTER TABLE addresses
    ADD UNIQUE INDEX uk_one_default_per_user (default_user_id);
