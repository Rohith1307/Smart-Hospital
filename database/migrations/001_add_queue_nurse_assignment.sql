-- Apply once to an existing medicore_db before starting the updated backend.
USE medicore_db;

ALTER TABLE patient_queue
    ADD COLUMN assigned_nurse_id BIGINT NULL AFTER assigned_doctor_id,
    ADD INDEX idx_queue_nurse (assigned_nurse_id),
    ADD CONSTRAINT fk_queue_nurse FOREIGN KEY (assigned_nurse_id) REFERENCES users (id);
