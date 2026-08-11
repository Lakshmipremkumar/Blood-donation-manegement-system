CREATE DATABASE IF NOT EXISTS blood_donation_db;
USE blood_donation_db;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS contact_messages;
DROP TABLE IF EXISTS donations;
DROP TABLE IF EXISTS blood_requests;
DROP TABLE IF EXISTS blood_stock;
DROP TABLE IF EXISTS donors;
DROP TABLE IF EXISTS hospitals;
DROP TABLE IF EXISTS admins;

SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE admins (
    admin_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(64) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE hospitals (
    hospital_id INT AUTO_INCREMENT PRIMARY KEY,
    hospital_name VARCHAR(150) NOT NULL,
    contact_person VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL,
    city VARCHAR(60) NOT NULL,
    address VARCHAR(255) NOT NULL,
    password_hash VARCHAR(64) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE donors (
    donor_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    gender VARCHAR(10) NOT NULL,
    date_of_birth DATE NOT NULL,
    blood_group VARCHAR(5) NOT NULL,
    phone VARCHAR(15) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    city VARCHAR(60) NOT NULL,
    address VARCHAR(255) NOT NULL,
    last_donation_date DATE NULL,
    eligibility_status VARCHAR(30) NOT NULL DEFAULT 'Eligible',
    password_hash VARCHAR(64) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE blood_stock (
    stock_id INT AUTO_INCREMENT PRIMARY KEY,
    blood_group VARCHAR(5) NOT NULL UNIQUE,
    units_available INT NOT NULL DEFAULT 0,
    low_stock_threshold INT NOT NULL DEFAULT 5,
    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CHECK (units_available >= 0),
    CHECK (low_stock_threshold >= 0)
) ENGINE=InnoDB;

CREATE TABLE blood_requests (
    request_id INT AUTO_INCREMENT PRIMARY KEY,
    hospital_id INT NOT NULL,
    patient_name VARCHAR(120) NOT NULL,
    blood_group VARCHAR(5) NOT NULL,
    units_required INT NOT NULL,
    urgency_level VARCHAR(20) NOT NULL DEFAULT 'Normal',
    reason VARCHAR(255) NOT NULL,
    request_status VARCHAR(20) NOT NULL DEFAULT 'Pending',
    request_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    processed_by_admin INT NULL,
    processed_at TIMESTAMP NULL,
    CONSTRAINT fk_requests_hospital FOREIGN KEY (hospital_id) REFERENCES hospitals(hospital_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_requests_admin FOREIGN KEY (processed_by_admin) REFERENCES admins(admin_id)
        ON DELETE SET NULL ON UPDATE CASCADE,
    CHECK (units_required > 0)
) ENGINE=InnoDB;

CREATE TABLE donations (
    donation_id INT AUTO_INCREMENT PRIMARY KEY,
    donor_id INT NOT NULL,
    blood_group VARCHAR(5) NOT NULL,
    units_donated INT NOT NULL,
    donation_date DATE NOT NULL,
    certificate_no VARCHAR(40) NOT NULL UNIQUE,
    notes VARCHAR(255) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_donations_donor FOREIGN KEY (donor_id) REFERENCES donors(donor_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CHECK (units_donated > 0)
) ENGINE=InnoDB;

CREATE TABLE contact_messages (
    message_id INT AUTO_INCREMENT PRIMARY KEY,
    donor_id INT NULL,
    hospital_id INT NULL,
    sender_name VARCHAR(100) NOT NULL,
    sender_email VARCHAR(100) NOT NULL,
    sender_phone VARCHAR(15) NULL,
    subject VARCHAR(150) NOT NULL,
    message TEXT NOT NULL,
    sender_type VARCHAR(20) NOT NULL DEFAULT 'Visitor',
    reply_status VARCHAR(20) NOT NULL DEFAULT 'Open',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    replied_at TIMESTAMP NULL,
    CONSTRAINT fk_messages_donor FOREIGN KEY (donor_id) REFERENCES donors(donor_id)
        ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT fk_messages_hospital FOREIGN KEY (hospital_id) REFERENCES hospitals(hospital_id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

INSERT INTO admins (full_name, username, password_hash) VALUES
('System Admin', 'admin', SHA2('Admin@123', 256));

INSERT INTO hospitals (hospital_name, contact_person, email, phone, city, address, password_hash) VALUES
('City Care Hospital', 'Dr. Meera Shah', 'citycare@example.com', '9876543210', 'Mumbai', '12 Marine Drive, Mumbai', SHA2('Hospital@123', 256)),
('Sunrise Medical Center', 'Dr. Arjun Rao', 'sunrise@example.com', '9123456780', 'Pune', '88 FC Road, Pune', SHA2('Hospital@123', 256));

INSERT INTO donors (full_name, gender, date_of_birth, blood_group, phone, email, city, address, last_donation_date, eligibility_status, password_hash) VALUES
('Rahul Sharma', 'Male', '1996-04-10', 'A+', '9000000001', 'rahul@example.com', 'Mumbai', 'Andheri West, Mumbai', '2025-12-01', 'Eligible', SHA2('Donor@123', 256)),
('Priya Verma', 'Female', '1998-09-18', 'O+', '9000000002', 'priya@example.com', 'Pune', 'Shivaji Nagar, Pune', '2025-11-15', 'Eligible', SHA2('Donor@123', 256)),
('Amit Patel', 'Male', '1995-02-22', 'B+', '9000000003', 'amit@example.com', 'Ahmedabad', 'Satellite, Ahmedabad', NULL, 'Eligible', SHA2('Donor@123', 256));

INSERT INTO blood_stock (blood_group, units_available, low_stock_threshold) VALUES
('A+', 12, 5),
('A-', 6, 4),
('B+', 8, 5),
('B-', 3, 3),
('AB+', 5, 2),
('AB-', 2, 2),
('O+', 15, 6),
('O-', 4, 3);

INSERT INTO blood_requests (hospital_id, patient_name, blood_group, units_required, urgency_level, reason, request_status, processed_by_admin) VALUES
(1, 'Neha Kapoor', 'O+', 2, 'Emergency', 'Accident case', 'Pending', NULL),
(2, 'Vikram Singh', 'A+', 1, 'Urgent', 'Surgery support', 'Approved', 1);

INSERT INTO donations (donor_id, blood_group, units_donated, donation_date, certificate_no, notes) VALUES
(1, 'A+', 1, '2026-04-20', 'CERT-A-1001', 'Regular donation'),
(2, 'O+', 1, '2026-03-18', 'CERT-O-1002', 'Healthy donation');

INSERT INTO contact_messages (donor_id, hospital_id, sender_name, sender_email, sender_phone, subject, message, sender_type, reply_status) VALUES
(1, NULL, 'Rahul Sharma', 'rahul@example.com', '9000000001', 'Donation Query', 'Can I donate again next month?', 'Donor', 'Open'),
(NULL, 1, 'City Care Hospital', 'citycare@example.com', '9876543210', 'Urgent Blood Request', 'Need 2 units of O+ immediately.', 'Hospital', 'In Progress');
