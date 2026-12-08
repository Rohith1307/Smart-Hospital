-- =============================================================
-- MediCore AI — Seed Data (SYNTHETIC / DEMO ONLY)
-- NOT real patient data. For development and demonstration use.
-- =============================================================

USE medicore_db;

-- ---- Roles ----
INSERT IGNORE INTO roles (name) VALUES
  ('ROLE_PATIENT'),
  ('ROLE_DOCTOR'),
  ('ROLE_NURSE'),
  ('ROLE_ADMIN');

-- ====================================================================
-- Demo Users
-- All passwords are: MediCore@123
-- BCrypt hash of MediCore@123 (cost=10):
-- $2a$10$JyC/Wgfr5dhBe7tkLrmCJ.thAyOabUzGKic2BdzydaUz82k.OACgm
-- ====================================================================

-- Demo Admin
INSERT IGNORE INTO users (full_name, email, password, phone, enabled, created_at, updated_at)
VALUES ('System Admin', 'admin@medicore.ai',
        '$2a$10$JyC/Wgfr5dhBe7tkLrmCJ.thAyOabUzGKic2BdzydaUz82k.OACgm',
        '+1-555-000-0001', 1, NOW(), NOW());

-- Demo Doctors
INSERT IGNORE INTO users (full_name, email, password, phone, enabled, created_at, updated_at)
VALUES
  ('Dr. Sarah Chen', 'sarah.chen@medicore.ai',
   '$2a$10$JyC/Wgfr5dhBe7tkLrmCJ.thAyOabUzGKic2BdzydaUz82k.OACgm',
   '+1-555-100-0001', 1, NOW(), NOW()),
  ('Dr. James Okafor', 'james.okafor@medicore.ai',
   '$2a$10$JyC/Wgfr5dhBe7tkLrmCJ.thAyOabUzGKic2BdzydaUz82k.OACgm',
   '+1-555-100-0002', 1, NOW(), NOW()),
  ('Dr. Priya Nair', 'priya.nair@medicore.ai',
   '$2a$10$JyC/Wgfr5dhBe7tkLrmCJ.thAyOabUzGKic2BdzydaUz82k.OACgm',
   '+1-555-100-0003', 1, NOW(), NOW());

-- Demo Nurses
INSERT IGNORE INTO users (full_name, email, password, phone, enabled, created_at, updated_at)
VALUES
  ('Nurse Maria Santos', 'maria.santos@medicore.ai',
   '$2a$10$JyC/Wgfr5dhBe7tkLrmCJ.thAyOabUzGKic2BdzydaUz82k.OACgm',
   '+1-555-200-0001', 1, NOW(), NOW()),
  ('Nurse David Kim', 'david.kim@medicore.ai',
   '$2a$10$JyC/Wgfr5dhBe7tkLrmCJ.thAyOabUzGKic2BdzydaUz82k.OACgm',
   '+1-555-200-0002', 1, NOW(), NOW());

-- Demo Patients
INSERT IGNORE INTO users (full_name, email, password, phone, enabled, created_at, updated_at)
VALUES
  ('Alex Johnson', 'alex.johnson@example.com',
   '$2a$10$JyC/Wgfr5dhBe7tkLrmCJ.thAyOabUzGKic2BdzydaUz82k.OACgm',
   '+1-555-300-0001', 1, NOW(), NOW()),
  ('Emma Williams', 'emma.williams@example.com',
   '$2a$10$JyC/Wgfr5dhBe7tkLrmCJ.thAyOabUzGKic2BdzydaUz82k.OACgm',
   '+1-555-300-0002', 1, NOW(), NOW()),
  ('Michael Brown', 'michael.brown@example.com',
   '$2a$10$JyC/Wgfr5dhBe7tkLrmCJ.thAyOabUzGKic2BdzydaUz82k.OACgm',
   '+1-555-300-0003', 1, NOW(), NOW());

-- ---- Assign Roles ----
-- Admin
INSERT IGNORE INTO user_roles (user_id, role_id)
  SELECT u.id, r.id FROM users u, roles r
  WHERE u.email = 'admin@medicore.ai' AND r.name = 'ROLE_ADMIN';

-- Doctors
INSERT IGNORE INTO user_roles (user_id, role_id)
  SELECT u.id, r.id FROM users u, roles r
  WHERE u.email IN ('sarah.chen@medicore.ai','james.okafor@medicore.ai','priya.nair@medicore.ai')
    AND r.name = 'ROLE_DOCTOR';

-- Nurses
INSERT IGNORE INTO user_roles (user_id, role_id)
  SELECT u.id, r.id FROM users u, roles r
  WHERE u.email IN ('maria.santos@medicore.ai','david.kim@medicore.ai')
    AND r.name = 'ROLE_NURSE';

-- Patients
INSERT IGNORE INTO user_roles (user_id, role_id)
  SELECT u.id, r.id FROM users u, roles r
  WHERE u.email IN ('alex.johnson@example.com','emma.williams@example.com','michael.brown@example.com')
    AND r.name = 'ROLE_PATIENT';

-- ---- Doctor Profiles ----
INSERT IGNORE INTO doctor_profiles (user_id, specialty, license_number, department, qualifications, bio, available, created_at, updated_at)
VALUES
  ((SELECT id FROM users WHERE email='sarah.chen@medicore.ai'),
   'Cardiology','LIC-DR-001','Cardiology Department',
   'MD, FACC – Johns Hopkins University',
   'Dr. Chen specializes in interventional cardiology with 12 years of clinical experience.',
   1, NOW(), NOW()),
  ((SELECT id FROM users WHERE email='james.okafor@medicore.ai'),
   'Neurology','LIC-DR-002','Neurology Department',
   'MD, PhD – University of Lagos; Residency at Mayo Clinic',
   'Dr. Okafor focuses on neurological disorders and stroke management.',
   1, NOW(), NOW()),
  ((SELECT id FROM users WHERE email='priya.nair@medicore.ai'),
   'General Medicine','LIC-DR-003','General Medicine',
   'MBBS, MD – AIIMS New Delhi',
   'Dr. Nair provides comprehensive primary care and internal medicine services.',
   1, NOW(), NOW());

-- ---- Nurse Profiles ----
INSERT IGNORE INTO nurse_profiles (user_id, nurse_id, ward, department, qualifications, available, created_at, updated_at)
VALUES
  ((SELECT id FROM users WHERE email='maria.santos@medicore.ai'),
   'NRS-001','Emergency Ward','Emergency Department','BSN, RN',1,NOW(),NOW()),
  ((SELECT id FROM users WHERE email='david.kim@medicore.ai'),
   'NRS-002','Cardiology Ward','Cardiology Department','BSN, RN',1,NOW(),NOW());

-- ---- Patient Profiles ----
INSERT IGNORE INTO patient_profiles (user_id, date_of_birth, gender, blood_type, allergies, medical_history, created_at, updated_at)
VALUES
  ((SELECT id FROM users WHERE email='alex.johnson@example.com'),
   '1990-05-15','MALE','A+','Penicillin (mild rash)','Hypertension (controlled)',NOW(),NOW()),
  ((SELECT id FROM users WHERE email='emma.williams@example.com'),
   '1985-11-22','FEMALE','O-','None known','Type 2 Diabetes (diet-controlled)',NOW(),NOW()),
  ((SELECT id FROM users WHERE email='michael.brown@example.com'),
   '2000-08-03','MALE','B+','Sulfa drugs','Asthma (mild, intermittent)',NOW(),NOW());

-- ====================================================================
-- Demo credentials summary (for README and development use only):
-- admin@medicore.ai        / MediCore@123  (ADMIN)
-- sarah.chen@medicore.ai   / MediCore@123  (DOCTOR - Cardiology)
-- james.okafor@medicore.ai / MediCore@123  (DOCTOR - Neurology)
-- priya.nair@medicore.ai   / MediCore@123  (DOCTOR - General Medicine)
-- maria.santos@medicore.ai / MediCore@123  (NURSE)
-- david.kim@medicore.ai    / MediCore@123  (NURSE)
-- alex.johnson@example.com / MediCore@123  (PATIENT)
-- emma.williams@example.com/ MediCore@123  (PATIENT)
-- michael.brown@example.com/ MediCore@123  (PATIENT)
-- ====================================================================
