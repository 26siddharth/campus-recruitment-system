-- Campus Recruitment System - MySQL Schema (reference; JPA ddl-auto=update creates tables)

CREATE DATABASE IF NOT EXISTS campus_recruitment_db;
USE campus_recruitment_db;

-- Users
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    approved BOOLEAN NOT NULL DEFAULT FALSE
);

-- Student details
CREATE TABLE IF NOT EXISTS student_details (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    branch VARCHAR(100),
    cgpa DOUBLE,
    skills VARCHAR(1000),
    backlogs INT DEFAULT 0,
    resume_path VARCHAR(500),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Company details
CREATE TABLE IF NOT EXISTS company_details (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    company_name VARCHAR(255),
    website VARCHAR(500),
    description VARCHAR(2000),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Drives
CREATE TABLE IF NOT EXISTS drives (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_id BIGINT NOT NULL,
    job_title VARCHAR(255) NOT NULL,
    job_description VARCHAR(2000),
    min_cgpa DOUBLE,
    eligible_branches VARCHAR(500),
    max_backlogs INT DEFAULT 0,
    package_offered DECIMAL(10,2),
    drive_date DATE,
    published BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (company_id) REFERENCES company_details(id)
);

-- Applications
CREATE TABLE IF NOT EXISTS applications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    drive_id BIGINT NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    applied_at DATETIME,
    UNIQUE KEY uk_student_drive (student_id, drive_id),
    FOREIGN KEY (student_id) REFERENCES student_details(id),
    FOREIGN KEY (drive_id) REFERENCES drives(id)
);

-- Placements
CREATE TABLE IF NOT EXISTS placements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL UNIQUE,
    drive_id BIGINT NOT NULL,
    package_amount DECIMAL(10,2),
    placement_date DATE,
    FOREIGN KEY (student_id) REFERENCES student_details(id),
    FOREIGN KEY (drive_id) REFERENCES drives(id)
);
