-- ============================================================================
-- VitalCare - Smart Healthcare Management System
-- MySQL 8 Relational Database Schema & Seed Data
-- ============================================================================

CREATE DATABASE IF NOT EXISTS vitalcare
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE vitalcare;

-- 1. Patients Table
CREATE TABLE IF NOT EXISTS patients (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    age INT NOT NULL,
    gender VARCHAR(20) NOT NULL,
    blood_group VARCHAR(10) NOT NULL,
    mobile_number VARCHAR(20) NOT NULL,
    medical_conditions VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 2. Doctors Table
CREATE TABLE IF NOT EXISTS doctors (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    specialization VARCHAR(100) NOT NULL,
    experience_years INT NOT NULL,
    rating DOUBLE NOT NULL,
    availability_status VARCHAR(30) NOT NULL,
    avatar_initials VARCHAR(10) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 3. Appointments Table
CREATE TABLE IF NOT EXISTS appointments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    doctor_id BIGINT NOT NULL,
    appointment_date DATE NOT NULL,
    appointment_time VARCHAR(20) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'Scheduled',
    consultation_notes VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_appointments_patient FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE,
    CONSTRAINT fk_appointments_doctor FOREIGN KEY (doctor_id) REFERENCES doctors(id) ON DELETE CASCADE
);

-- 4. Prescriptions Table
CREATE TABLE IF NOT EXISTS prescriptions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    doctor_name VARCHAR(120) NOT NULL,
    diagnosis VARCHAR(255) NOT NULL,
    medicines TEXT NOT NULL,
    prescription_notes TEXT,
    prescription_date DATE NOT NULL,
    qr_code_token VARCHAR(100) NOT NULL UNIQUE,
    qr_code_base64 LONGTEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_prescriptions_patient FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE
);

-- 5. Medicine Reminders Table
CREATE TABLE IF NOT EXISTS medicine_reminders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    medicine_name VARCHAR(150) NOT NULL,
    dosage VARCHAR(80) NOT NULL,
    frequency VARCHAR(80) NOT NULL,
    reminder_times VARCHAR(150) NOT NULL,
    meal_instruction VARCHAR(50) NOT NULL,
    duration VARCHAR(80) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'Pending',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_reminders_patient FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE
);

-- 6. Medicines Catalog Table
CREATE TABLE IF NOT EXISTS medicines (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL UNIQUE,
    pack_description VARCHAR(100) NOT NULL,
    manufacturer VARCHAR(100) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    category VARCHAR(80) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 7. Medicine Orders Table
CREATE TABLE IF NOT EXISTS medicine_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_code VARCHAR(50) NOT NULL UNIQUE,
    patient_id BIGINT NOT NULL,
    subtotal DECIMAL(10, 2) NOT NULL,
    discount DECIMAL(10, 2) NOT NULL,
    final_total DECIMAL(10, 2) NOT NULL,
    order_status VARCHAR(30) NOT NULL DEFAULT 'Confirmed (Demo)',
    ordered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_orders_patient FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE
);

-- 8. Medicine Order Items Table
CREATE TABLE IF NOT EXISTS medicine_order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    medicine_id BIGINT NOT NULL,
    medicine_name VARCHAR(150) NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    quantity INT NOT NULL,
    line_total DECIMAL(10, 2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES medicine_orders(id) ON DELETE CASCADE,
    CONSTRAINT fk_order_items_medicine FOREIGN KEY (medicine_id) REFERENCES medicines(id) ON DELETE CASCADE
);

-- 9. Chronic Care Subscriptions Table
CREATE TABLE IF NOT EXISTS subscriptions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    plan_name VARCHAR(120) NOT NULL,
    condition_focus VARCHAR(150) NOT NULL,
    discount_percent INT NOT NULL DEFAULT 20,
    delivery_frequency VARCHAR(50) NOT NULL DEFAULT 'Monthly Auto-Refill',
    status VARCHAR(30) NOT NULL DEFAULT 'Active',
    subscribed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_subscriptions_patient FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE
);

-- ============================================================================
-- Seed Data: Doctors
-- ============================================================================
INSERT IGNORE INTO doctors (full_name, email, specialization, experience_years, rating, availability_status, avatar_initials) VALUES
('Dr. Sneha Kapoor', 'sneha.kapoor@vitalcare.demo', 'Cardiologist', 12, 4.9, 'Online', 'SK'),
('Dr. Rajiv Mehta', 'rajiv.mehta@vitalcare.demo', 'Diabetologist', 9, 4.7, 'Online', 'RM'),
('Dr. Priya Nair', 'priya.nair@vitalcare.demo', 'General Physician', 7, 4.8, 'Busy', 'PN'),
('Dr. Arjun Patel', 'arjun.patel@vitalcare.demo', 'Neurologist', 15, 4.6, 'Online', 'AP');

-- ============================================================================
-- Seed Data: Medicines
-- ============================================================================
INSERT IGNORE INTO medicines (name, pack_description, manufacturer, price, category) VALUES
('Metformin 500mg', 'Strip of 15 tablets', 'Cipla', 42.00, 'Diabetes Care'),
('Amlodipine 5mg', 'Strip of 10 tablets', 'Sun Pharma', 38.00, 'Blood Pressure'),
('Atorvastatin 10mg', 'Strip of 10 tablets', 'Dr. Reddy''s', 55.00, 'Heart & Cholesterol');
