-- Apply once to existing databases before starting the updated backend.
USE medicore_db;

ALTER TABLE notifications
    ADD COLUMN resource_type VARCHAR(40) NULL AFTER message,
    ADD COLUMN resource_id BIGINT NULL AFTER resource_type;
