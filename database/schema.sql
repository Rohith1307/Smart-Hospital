-- =============================================================
-- MediCore AI — Database Schema
-- MySQL 8.x
-- Run this ONCE to initialize from scratch (Hibernate auto-creates
-- tables in development; use this for production or fresh setups)
-- =============================================================

CREATE DATABASE IF NOT EXISTS medicore_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE medicore_db;

-- ---- roles ----
CREATE TABLE IF NOT EXISTS roles (
    id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(20) NOT NULL UNIQUE
);

-- ---- users ----
CREATE TABLE IF NOT EXISTS users (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name  VARCHAR(100)  NOT NULL,
    email      VARCHAR(150)  NOT NULL UNIQUE,
    password   VARCHAR(255)  NOT NULL,
    phone      VARCHAR(20),
    avatar_data_url MEDIUMTEXT,
    enabled    TINYINT(1)    NOT NULL DEFAULT 1,
    restricted_at DATETIME(6),
    deleted_at DATETIME(6),
    deletion_reason VARCHAR(500),
    created_at DATETIME(6)   NOT NULL,
    updated_at DATETIME(6)   NOT NULL,
    INDEX idx_users_email (email)
);

-- ---- user_roles (join table) ----
CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles (id)
);

-- ---- patient_profiles ----
CREATE TABLE IF NOT EXISTS patient_profiles (
    id                       BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id                  BIGINT       NOT NULL UNIQUE,
    date_of_birth            DATE         NOT NULL,
    gender                   VARCHAR(20),
    blood_type               VARCHAR(10),
    address                  VARCHAR(500),
    emergency_contact_name   VARCHAR(100),
    emergency_contact_phone  VARCHAR(20),
    allergies                TEXT,
    current_medications      TEXT,
    medical_history          TEXT,
    created_at               DATETIME(6)  NOT NULL,
    updated_at               DATETIME(6)  NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

-- ---- doctor_profiles ----
CREATE TABLE IF NOT EXISTS doctor_profiles (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT       NOT NULL UNIQUE,
    specialty       VARCHAR(100),
    license_number  VARCHAR(50),
    department      VARCHAR(100),
    qualifications  VARCHAR(200),
    bio             TEXT,
    available       TINYINT(1)   NOT NULL DEFAULT 1,
    created_at      DATETIME(6)  NOT NULL,
    updated_at      DATETIME(6)  NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

-- ---- nurse_profiles ----
CREATE TABLE IF NOT EXISTS nurse_profiles (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT       NOT NULL UNIQUE,
    nurse_id        VARCHAR(50),
    ward            VARCHAR(100),
    department      VARCHAR(100),
    qualifications  VARCHAR(200),
    available       TINYINT(1)   NOT NULL DEFAULT 1,
    created_at      DATETIME(6)  NOT NULL,
    updated_at      DATETIME(6)  NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

-- ---- triage_assessments ----
CREATE TABLE IF NOT EXISTS triage_assessments (
    id                     BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_id             BIGINT       NOT NULL,
    primary_symptom        VARCHAR(200) NOT NULL,
    symptom_description    TEXT,
    symptom_duration       VARCHAR(100),
    severity_score         INT          NOT NULL,
    temperature            DOUBLE,
    heart_rate             INT,
    blood_pressure         VARCHAR(20),
    oxygen_saturation      INT,
    respiratory_rate       INT,
    age                    INT,
    relevant_history       TEXT,
    allergies              TEXT,
    current_medications    TEXT,
    urgency_level          VARCHAR(20),
    risk_score             INT,
    score_type             VARCHAR(50),
    recommended_specialty  VARCHAR(100),
    risk_factors           TEXT,
    recommended_action     VARCHAR(200),
    requires_human_review  TINYINT(1)   NOT NULL DEFAULT 1,
    model_version          VARCHAR(50),
    status                 VARCHAR(20)  NOT NULL DEFAULT 'PENDING_REVIEW',
    clinician_override_note TEXT,
    reviewed_by            BIGINT,
    created_at             DATETIME(6)  NOT NULL,
    reviewed_at            DATETIME(6),
    INDEX idx_triage_patient (patient_id),
    INDEX idx_triage_created (created_at),
    FOREIGN KEY (patient_id) REFERENCES users (id),
    FOREIGN KEY (reviewed_by) REFERENCES users (id)
);

-- ---- appointments ----
CREATE TABLE IF NOT EXISTS appointments (
    id                      BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_id              BIGINT       NOT NULL,
    doctor_id               BIGINT,
    appointment_date_time   DATETIME(6)  NOT NULL,
    specialty               VARCHAR(100),
    reason                  VARCHAR(200),
    status                  VARCHAR(20)  NOT NULL DEFAULT 'SCHEDULED',
    notes                   TEXT,
    hidden_from_doctor_at   DATETIME(6),
    hidden_from_patient_at  DATETIME(6),
    created_at              DATETIME(6)  NOT NULL,
    updated_at              DATETIME(6)  NOT NULL,
    INDEX idx_appt_patient (patient_id),
    INDEX idx_appt_doctor (doctor_id),
    INDEX idx_appt_datetime (appointment_date_time),
    FOREIGN KEY (patient_id) REFERENCES users (id),
    FOREIGN KEY (doctor_id)  REFERENCES users (id)
);

-- ---- notifications ----
CREATE TABLE IF NOT EXISTS notifications (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT       NOT NULL,
    title      VARCHAR(200) NOT NULL,
    message    TEXT,
    resource_type VARCHAR(40),
    resource_id BIGINT,
    type       VARCHAR(30),
    is_read    TINYINT(1)   NOT NULL DEFAULT 0,
    created_at DATETIME(6)  NOT NULL,
    INDEX idx_notif_user (user_id),
    INDEX idx_notif_read (is_read),
    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

-- ---- audit_logs ----
CREATE TABLE IF NOT EXISTS audit_logs (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id       BIGINT,
    action        VARCHAR(100) NOT NULL,
    resource_type VARCHAR(100),
    resource_id   BIGINT,
    details       TEXT,
    ip_address    VARCHAR(50),
    created_at    DATETIME(6)  NOT NULL,
    INDEX idx_audit_user (user_id),
    INDEX idx_audit_action (action),
    INDEX idx_audit_created (created_at),
    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE SET NULL
);

-- ---- vital_signs ----
CREATE TABLE IF NOT EXISTS vital_signs (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_id         BIGINT       NOT NULL,
    recorded_by        BIGINT,
    temperature        DOUBLE,
    heart_rate         INT,
    blood_pressure     VARCHAR(20),
    oxygen_saturation  INT,
    respiratory_rate   INT,
    weight             DOUBLE,
    height             DOUBLE,
    bmi                DOUBLE,
    source             VARCHAR(50),
    notes              TEXT,
    recorded_at        DATETIME(6)  NOT NULL,
    created_at         DATETIME(6)  NOT NULL,
    INDEX idx_vitals_patient  (patient_id),
    INDEX idx_vitals_recorded (recorded_at),
    FOREIGN KEY (patient_id)  REFERENCES users (id),
    FOREIGN KEY (recorded_by) REFERENCES users (id)
);

-- ---- consultation_notes ----
CREATE TABLE IF NOT EXISTS consultation_notes (
    id                    BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_id            BIGINT       NOT NULL,
    doctor_id             BIGINT       NOT NULL,
    appointment_id        BIGINT,
    subjective            TEXT         NOT NULL,
    objective             TEXT,
    assessment            TEXT,
    plan                  TEXT,
    diagnosis             TEXT,
    follow_up_instructions TEXT,
    is_private            TINYINT(1)   NOT NULL DEFAULT 0,
    hidden_from_doctor_at DATETIME(6),
    hidden_from_patient_at DATETIME(6),
    created_at            DATETIME(6)  NOT NULL,
    updated_at            DATETIME(6)  NOT NULL,
    INDEX idx_consult_patient (patient_id),
    INDEX idx_consult_doctor  (doctor_id),
    FOREIGN KEY (patient_id)     REFERENCES users (id),
    FOREIGN KEY (doctor_id)      REFERENCES users (id),
    FOREIGN KEY (appointment_id) REFERENCES appointments (id)
);

-- ---- prescriptions ----
CREATE TABLE IF NOT EXISTS prescriptions (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_id       BIGINT       NOT NULL,
    doctor_id        BIGINT       NOT NULL,
    medication_name  VARCHAR(200) NOT NULL,
    dosage           VARCHAR(100),
    frequency        VARCHAR(100),
    duration         VARCHAR(100),
    instructions     TEXT,
    prescribed_date  DATE         NOT NULL,
    expiry_date      DATE,
    status           VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    notes            TEXT,
    hidden_from_doctor_at DATETIME(6),
    hidden_from_patient_at DATETIME(6),
    created_at       DATETIME(6)  NOT NULL,
    updated_at       DATETIME(6)  NOT NULL,
    INDEX idx_rx_patient (patient_id),
    INDEX idx_rx_doctor  (doctor_id),
    FOREIGN KEY (patient_id) REFERENCES users (id),
    FOREIGN KEY (doctor_id)  REFERENCES users (id)
);

-- ---- patient_queue ----
CREATE TABLE IF NOT EXISTS patient_queue (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    triage_id           BIGINT       NOT NULL UNIQUE,
    patient_id          BIGINT       NOT NULL,
    assigned_doctor_id  BIGINT,
    assigned_nurse_id   BIGINT,
    urgency_level       VARCHAR(20)  NOT NULL,
    status              VARCHAR(30)  NOT NULL DEFAULT 'WAITING',
    position            INT          NOT NULL,
    called_at           DATETIME(6),
    started_at          DATETIME(6),
    completed_at        DATETIME(6),
    nursing_completed_at DATETIME(6),
    clinician_note      TEXT,
    created_at          DATETIME(6)  NOT NULL,
    updated_at          DATETIME(6)  NOT NULL,
    INDEX idx_queue_status  (status),
    INDEX idx_queue_urgency (urgency_level),
    INDEX idx_queue_patient (patient_id),
    INDEX idx_queue_nurse   (assigned_nurse_id),
    FOREIGN KEY (triage_id)          REFERENCES triage_assessments (id),
    FOREIGN KEY (patient_id)         REFERENCES users (id),
    FOREIGN KEY (assigned_doctor_id) REFERENCES users (id),
    FOREIGN KEY (assigned_nurse_id)  REFERENCES users (id)
);
