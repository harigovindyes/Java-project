-- JobVerify schema — MySQL 8.0 CE compatible (also runs on 8.4).
-- Notes for 8.0 CE:
--   * CHECK constraints are enforced from 8.0.16 onwards (silently ignored before).
--   * utf8mb4_0900_ai_ci is the 8.0 default collation and is set explicitly here.
--   * Seed inserts use a row alias instead of the deprecated VALUES(col) in upsert.

CREATE DATABASE IF NOT EXISTS jobverify_db
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_0900_ai_ci;
USE jobverify_db;

-- Users table: stores both Applicants and HR users.
-- user_type is restricted to the two application roles.
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone VARCHAR(30) NOT NULL,
    password VARCHAR(255) NOT NULL,
    user_type VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_user_type CHECK (user_type IN ('APPLICANT', 'HR'))
);

-- Extended profile for applicants (one row per applicant user).
CREATE TABLE IF NOT EXISTS applicants (
    applicant_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    education VARCHAR(255) DEFAULT 'Not specified',
    experience VARCHAR(255) DEFAULT 'Not specified',
    skills VARCHAR(255) DEFAULT 'Not specified',
    resume_path VARCHAR(255) DEFAULT 'N/A',
    preferred_location VARCHAR(100) DEFAULT 'Not specified',
    verification_status VARCHAR(30) DEFAULT 'PENDING',
    FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE CASCADE ON UPDATE CASCADE
);

-- Extended profile for HR users (one row per HR user).
CREATE TABLE IF NOT EXISTS hr_profiles (
    hr_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    company_name VARCHAR(150) NOT NULL DEFAULT '',
    department VARCHAR(100) DEFAULT '',
    FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE CASCADE ON UPDATE CASCADE
);

-- Jobs posted by HR users.
CREATE TABLE IF NOT EXISTS jobs (
    job_id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    company_name VARCHAR(150) NOT NULL,
    location VARCHAR(120) DEFAULT '',
    description TEXT,
    requirements TEXT,
    posted_by_user_id INT NOT NULL,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (posted_by_user_id) REFERENCES users(user_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX idx_jobs_active (active),
    INDEX idx_jobs_posted_by (posted_by_user_id)
);

-- Applications: one applicant can apply to one job only once.
-- The UNIQUE(job_id, applicant_id) constraint enforces this at DB level.
CREATE TABLE IF NOT EXISTS applications (
    application_id INT AUTO_INCREMENT PRIMARY KEY,
    job_id INT NOT NULL,
    applicant_id INT NOT NULL,
    cover_letter TEXT,
    status VARCHAR(30) DEFAULT 'PENDING',
    submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    decision_remark TEXT,
    FOREIGN KEY (job_id) REFERENCES jobs(job_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (applicant_id) REFERENCES users(user_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    UNIQUE KEY uq_job_applicant (job_id, applicant_id),
    CONSTRAINT chk_app_status CHECK (status IN ('PENDING', 'UNDER_REVIEW', 'APPROVED', 'REJECTED'))
);

-- Verification items per application (e.g. Education, Experience, Resume).
CREATE TABLE IF NOT EXISTS verifications (
    verification_id INT AUTO_INCREMENT PRIMARY KEY,
    application_id INT NOT NULL,
    item_name VARCHAR(100) NOT NULL,
    status VARCHAR(30) DEFAULT 'PENDING',
    remarks TEXT,
    verified_by_user_id INT,
    FOREIGN KEY (application_id) REFERENCES applications(application_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (verified_by_user_id) REFERENCES users(user_id)
        ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT chk_ver_status CHECK (status IN ('PENDING', 'VERIFIED', 'FLAGGED', 'REJECTED'))
);

-- Seed demo accounts (passwords are plain text for viva simplicity).
-- Seed demo accounts (passwords are plain text for viva simplicity).
-- Row alias avoids the VALUES(col) form deprecated in MySQL 8.0.20+.
INSERT INTO users (name, email, phone, password, user_type)
VALUES ('HR Manager', 'hr@jobverify.com', '1234567890', 'admin123', 'HR') AS new
ON DUPLICATE KEY UPDATE name = new.name;

INSERT INTO users (name, email, phone, password, user_type)
VALUES ('Sample Applicant', 'applicant@jobverify.com', '9876543210', 'pass123', 'APPLICANT') AS new
ON DUPLICATE KEY UPDATE name = new.name;

