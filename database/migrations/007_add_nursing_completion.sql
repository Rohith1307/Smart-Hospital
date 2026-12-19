-- Apply once to an existing medicore_db before starting the updated backend.
USE medicore_db;

ALTER TABLE patient_queue
    ADD COLUMN nursing_completed_at DATETIME(6) NULL AFTER completed_at;
