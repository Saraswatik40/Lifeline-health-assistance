-- Life Line – A Health Assistance Web App (MySQL 8+ Schema Reference)
-- Note: Spring Boot Hibernate (ddl-auto=update) + DataInitializer automatically
-- creates/updates tables and seeds sample data on startup.

CREATE DATABASE IF NOT EXISTS lifeline_db;
USE lifeline_db;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(255),
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(255),
    role VARCHAR(50) DEFAULT 'ROLE_USER',
    enabled BIT(1) DEFAULT b'1',
    created_at DATETIME(6)
);

CREATE TABLE IF NOT EXISTS health_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    age INT,
    gender VARCHAR(50),
    blood_group VARCHAR(20),
    height_cm DOUBLE,
    weight_kg DOUBLE,
    allergies VARCHAR(500),
    chronic_conditions VARCHAR(500),
    emergency_contact VARCHAR(255),
    emergency_contact_name VARCHAR(255),
    address VARCHAR(255),
    user_id BIGINT NOT NULL UNIQUE,
    CONSTRAINT fk_hp_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS doctors (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    specialization VARCHAR(255) NOT NULL,
    hospital VARCHAR(255),
    experience_years INT,
    consultation_fee DOUBLE,
    available_days VARCHAR(255),
    available_hours VARCHAR(255),
    rating DOUBLE DEFAULT 4.8,
    bio VARCHAR(1000),
    active BIT(1) DEFAULT b'1'
);

CREATE TABLE IF NOT EXISTS appointments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    doctor_name VARCHAR(255),
    specialization VARCHAR(255),
    consultation_type VARCHAR(50) DEFAULT 'IN_PERSON',
    appointment_date DATE,
    appointment_time TIME,
    status VARCHAR(50) DEFAULT 'PENDING',
    notes VARCHAR(1000),
    doctor_id BIGINT,
    user_id BIGINT NOT NULL,
    CONSTRAINT fk_appt_doctor FOREIGN KEY (doctor_id) REFERENCES doctors(id) ON DELETE SET NULL,
    CONSTRAINT fk_appt_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS medical_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    record_title VARCHAR(255),
    record_type VARCHAR(100) DEFAULT 'General',
    doctor_name VARCHAR(255),
    hospital_name VARCHAR(255),
    description VARCHAR(2000),
    record_date DATE,
    user_id BIGINT NOT NULL,
    CONSTRAINT fk_record_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS medicines (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    medicine_name VARCHAR(255),
    dosage VARCHAR(255),
    frequency VARCHAR(255),
    reminder_time TIME,
    start_date DATE,
    end_date DATE,
    notes VARCHAR(500),
    active BIT(1) DEFAULT b'1',
    user_id BIGINT NOT NULL,
    CONSTRAINT fk_med_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS health_tips (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    category VARCHAR(100) NOT NULL,
    summary VARCHAR(500),
    content VARCHAR(2000),
    icon_class VARCHAR(100),
    created_at DATETIME(6)
);

CREATE TABLE IF NOT EXISTS emergency_contacts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    relationship VARCHAR(255),
    phone VARCHAR(100) NOT NULL,
    category VARCHAR(100) DEFAULT 'PERSONAL',
    address VARCHAR(255),
    user_id BIGINT NULL,
    CONSTRAINT fk_em_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS chat_messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    sender VARCHAR(20) NOT NULL,
    message VARCHAR(3000) NOT NULL,
    created_at DATETIME(6),
    CONSTRAINT fk_chat_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS symptom_check_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    symptoms VARCHAR(1000) NOT NULL,
    duration VARCHAR(100),
    severity VARCHAR(50),
    urgency_level VARCHAR(50),
    assessment VARCHAR(2500),
    recommended_specialization VARCHAR(255),
    created_at DATETIME(6),
    CONSTRAINT fk_sym_user FOREIGN KEY (user_id) REFERENCES users(id)
);
