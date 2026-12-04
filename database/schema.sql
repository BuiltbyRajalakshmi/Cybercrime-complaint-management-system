-- =====================================================================
--  Cyber Crime Complaint Management System
--  Database engine : MySQL 5.7+ / 8.x
--  Run this entire script in MySQL Workbench / mysql CLI before
--  running the Java application.
-- =====================================================================

DROP DATABASE IF EXISTS cybercrime_db;
CREATE DATABASE cybercrime_db;
USE cybercrime_db;

-- ---------------------------------------------------------------------
-- Table: users
-- Holds all three kinds of accounts: CITIZEN, ADMIN, INVESTIGATOR
-- ---------------------------------------------------------------------
CREATE TABLE users (
    user_id         INT AUTO_INCREMENT PRIMARY KEY,
    full_name       VARCHAR(100)  NOT NULL,
    email           VARCHAR(100)  NOT NULL UNIQUE,
    password_hash   VARCHAR(256)  NOT NULL,
    phone           VARCHAR(15),
    address         VARCHAR(255),
    role            ENUM('CITIZEN','ADMIN','INVESTIGATOR') NOT NULL,
    badge_number    VARCHAR(50)   NULL,
    is_active       TINYINT(1)    NOT NULL DEFAULT 1,
    created_at      TIMESTAMP     DEFAULT CURRENT_TIMESTAMP
);

-- ---------------------------------------------------------------------
-- Table: complaints
-- One row per cyber-crime complaint filed by a citizen
-- ---------------------------------------------------------------------
CREATE TABLE complaints (
    complaint_id              INT AUTO_INCREMENT PRIMARY KEY,
    citizen_id                INT NOT NULL,
    crime_type                VARCHAR(100) NOT NULL,
    title                     VARCHAR(150) NOT NULL,
    description               TEXT NOT NULL,
    incident_date             DATE,
    filed_date                TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    location                  VARCHAR(255),
    evidence_details          TEXT,
    status                    ENUM('PENDING','ASSIGNED','UNDER_INVESTIGATION','RESOLVED','CLOSED','REJECTED')
                              NOT NULL DEFAULT 'PENDING',
    priority                  ENUM('LOW','MEDIUM','HIGH','CRITICAL') NOT NULL DEFAULT 'MEDIUM',
    assigned_investigator_id  INT NULL,
    assigned_date             TIMESTAMP NULL,
    closed_date                TIMESTAMP NULL,
    CONSTRAINT fk_complaint_citizen
        FOREIGN KEY (citizen_id) REFERENCES users(user_id),
    CONSTRAINT fk_complaint_investigator
        FOREIGN KEY (assigned_investigator_id) REFERENCES users(user_id)
);

-- ---------------------------------------------------------------------
-- Table: complaint_updates
-- Investigation log / audit trail, one row per status change or remark
-- ---------------------------------------------------------------------
CREATE TABLE complaint_updates (
    update_id          INT AUTO_INCREMENT PRIMARY KEY,
    complaint_id        INT NOT NULL,
    updated_by           INT NOT NULL,
    remark                TEXT NOT NULL,
    status_at_update      VARCHAR(30) NOT NULL,
    update_date            TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_update_complaint
        FOREIGN KEY (complaint_id) REFERENCES complaints(complaint_id),
    CONSTRAINT fk_update_user
        FOREIGN KEY (updated_by) REFERENCES users(user_id)
);

-- ---------------------------------------------------------------------
-- Seed: default Admin account
-- Login email : admin@cybercell.gov.in
-- Login password : Admin@123
-- (password_hash below is SHA-256("Admin@123") -- matches PasswordUtil.java)
-- ---------------------------------------------------------------------
INSERT INTO users (full_name, email, password_hash, phone, role, is_active)
VALUES (
    'System Admin',
    'admin@cybercell.gov.in',
    'e86f78a8a3caf0b60d8e74e5942aa6d86dc150cd3c03338aef25b7d2d7e3acc7',
    '9999999999',
    'ADMIN',
    1
);

-- ---------------------------------------------------------------------
-- Seed: one sample investigator account
-- Login email : investigator@cybercell.gov.in
-- Login password : Invest@123
-- ---------------------------------------------------------------------
INSERT INTO users (full_name, email, password_hash, phone, role, badge_number, is_active)
VALUES (
    'Inspector R. Sharma',
    'investigator@cybercell.gov.in',
    SHA2('Invest@123', 256),
    '9888888888',
    'INVESTIGATOR',
    'INV-1001',
    1
);

-- Helpful indexes for common lookups
CREATE INDEX idx_complaints_status ON complaints(status);
CREATE INDEX idx_complaints_citizen ON complaints(citizen_id);
CREATE INDEX idx_complaints_investigator ON complaints(assigned_investigator_id);
