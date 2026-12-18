-- Apply once to existing databases before starting the updated backend.
USE medicore_db;

ALTER TABLE users
    ADD COLUMN restricted_at DATETIME(6) NULL AFTER enabled,
    ADD COLUMN deleted_at DATETIME(6) NULL AFTER restricted_at,
    ADD COLUMN deletion_reason VARCHAR(500) NULL AFTER deleted_at;
