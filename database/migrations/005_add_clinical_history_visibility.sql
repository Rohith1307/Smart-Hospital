-- Apply once to existing databases before starting the updated backend.
USE medicore_db;

ALTER TABLE consultation_notes
    ADD COLUMN hidden_from_doctor_at DATETIME(6) NULL,
    ADD COLUMN hidden_from_patient_at DATETIME(6) NULL;

ALTER TABLE prescriptions
    ADD COLUMN hidden_from_doctor_at DATETIME(6) NULL,
    ADD COLUMN hidden_from_patient_at DATETIME(6) NULL;
