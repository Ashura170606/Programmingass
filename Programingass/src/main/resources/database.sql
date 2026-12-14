-- ========================================================
-- Database Schema for Fitness Membership & Attendance System
-- Database: fitness_db
-- ========================================================

CREATE DATABASE IF NOT EXISTS fitness_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE fitness_db;

-- 1. Table: staff
CREATE TABLE IF NOT EXISTS staff (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL DEFAULT 'STAFF',
    full_name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Table: package_type
CREATE TABLE IF NOT EXISTS package_type (
    id INT AUTO_INCREMENT PRIMARY KEY,
    type_name VARCHAR(50) NOT NULL UNIQUE,
    default_price DOUBLE NOT NULL DEFAULT 0.0, -- Monthly unit price ($/month)
    default_duration INT NOT NULL DEFAULT 1,
    description TEXT
);

-- 3. Table: membership_tier
CREATE TABLE IF NOT EXISTS membership_tier (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tier_name VARCHAR(50) NOT NULL UNIQUE,
    discount_percent DOUBLE NOT NULL DEFAULT 0.0,
    benefits TEXT
);

-- 4. Table: member
CREATE TABLE IF NOT EXISTS member (
    id INT AUTO_INCREMENT PRIMARY KEY,
    member_code VARCHAR(50) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    package_type_id INT,
    gender VARCHAR(20) NOT NULL DEFAULT 'Other',
    membership_tier_id INT,
    phone_number VARCHAR(25),
    price DOUBLE NOT NULL DEFAULT 0.0, -- Price per month ($/month)
    duration INT NOT NULL DEFAULT 1, -- Duration in months
    active_status VARCHAR(20) NOT NULL DEFAULT 'Active',
    check_in_count INT NOT NULL DEFAULT 0,
    created_by VARCHAR(50) DEFAULT 'System',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_member_package FOREIGN KEY (package_type_id) REFERENCES package_type(id) ON DELETE SET NULL,
    CONSTRAINT fk_member_tier FOREIGN KEY (membership_tier_id) REFERENCES membership_tier(id) ON DELETE SET NULL
);

-- ========================================================
-- Seed Initial Demo Data (Monthly Price Strategy, No Emojis)
-- Total Revenue = Price ($/mo) * Duration (Months)
-- ========================================================

-- Insert Staff Accounts
INSERT INTO staff (username, password, role, full_name) VALUES
('admin', 'admin123', 'ADMIN', 'System Administrator'),
('staff1', 'staff123', 'STAFF', 'Nguyen Van Thu Ngan')
ON DUPLICATE KEY UPDATE full_name=VALUES(full_name);

-- Insert Package Types (Price represents monthly rate)
INSERT INTO package_type (type_name, default_price, default_duration, description) VALUES
('Daily', 5.0, 1, 'Standard single-day gym floor access ($5 per session)'),
('Monthly', 45.0, 1, 'Standard 1-month full gym access ($45/month)'),
('Yearly', 35.0, 12, 'Annual full access membership with discounted rate ($35/month = $420 total)'),
('VIP', 65.0, 12, 'All-access VIP tier with personal trainer and sauna ($65/month = $780 total)')
ON DUPLICATE KEY UPDATE default_price=VALUES(default_price), default_duration=VALUES(default_duration);

-- Insert Membership Tiers
INSERT INTO membership_tier (tier_name, discount_percent, benefits) VALUES
('Standard', 0.0, 'Basic gym floor amenities and standard locker access'),
('Premium', 10.0, '10% discount on beverage shop, complimentary towel service and pool access'),
('Elite', 20.0, '20% discount on all club services, priority lounge, sauna and spa facilities')
ON DUPLICATE KEY UPDATE discount_percent=VALUES(discount_percent);

-- Insert Initial Members (Revenue = Price * Duration)
INSERT INTO member (member_code, full_name, package_type_id, gender, membership_tier_id, phone_number, price, duration, active_status, check_in_count, created_by) VALUES
('MEM001', 'Tran Van An', 1, 'Male', 1, '0901234567', 5.0, 1, 'Active', 3, 'admin'),     -- Total: $5.00
('MEM002', 'Le Thi Bich', 2, 'Female', 2, '0912345678', 45.0, 1, 'Active', 12, 'admin'),   -- Total: $45.00
('MEM003', 'Nguyen Van Cuong', 3, 'Male', 2, '0923456789', 35.0, 12, 'Active', 48, 'admin'), -- Total: $420.00
('MEM004', 'Pham Minh Dung', 4, 'Male', 3, '0934567890', 65.0, 12, 'Active', 75, 'admin'),  -- Total: $780.00 (Price > $50)
('MEM005', 'Hoang My Hanh', 2, 'Female', 1, '0945678901', 45.0, 1, 'Expired', 20, 'staff1'), -- Total: $45.00
('MEM006', 'Dang Quoc Khanh', 3, 'Male', 3, '0956789012', 35.0, 12, 'Expired', 95, 'staff1'),-- Total: $420.00
('MEM007', 'Vo Thi Lan', 1, 'Female', 1, '0967890123', 5.0, 1, 'Frozen', 1, 'staff1'),    -- Total: $5.00
('MEM008', 'Bui Tuan Kiet', 4, 'Male', 2, '0978901234', 60.0, 3, 'Active', 15, 'admin')     -- Total: $180.00 (Price > $50)
ON DUPLICATE KEY UPDATE price=VALUES(price), duration=VALUES(duration), full_name=VALUES(full_name);
