/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Other/SQLTemplate.sql to edit this template
 */
/**
 * Author:  Admin
 * Created: 14 Aug 2026
 */
-- ============================================================
-- BHotelSystem - Hotel Reservation Management System
-- Database : hotel_reservation_system
-- MySQL 8.0+ (InnoDB)
-- ============================================================

DROP DATABASE IF EXISTS hotel_reservation_system;

CREATE DATABASE hotel_reservation_system;

USE hotel_reservation_system;

-- ------------------------------------------------------------
-- 1. STAFF  (Manager / Receptionist login)
-- ------------------------------------------------------------
CREATE TABLE staff (
    staff_id      INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    role          ENUM('Manager', 'Receptionist') NOT NULL,
    email         VARCHAR(100) UNIQUE,
    phone         VARCHAR(20),
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 2. GUESTS
-- ------------------------------------------------------------
CREATE TABLE guests (
    guest_id      INT AUTO_INCREMENT PRIMARY KEY,
    first_name    VARCHAR(50)  NOT NULL,
    last_name     VARCHAR(50)  NOT NULL,
    email         VARCHAR(100) NOT NULL UNIQUE,
    phone         VARCHAR(20)  NOT NULL,
    id_number     VARCHAR(30),
    address       VARCHAR(255),
    registered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_guest_email CHECK (email LIKE '%_@__%.__%')
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 3. ROOM TYPES
-- ------------------------------------------------------------
CREATE TABLE room_types (
    room_type_id  INT AUTO_INCREMENT PRIMARY KEY,
    type_name     VARCHAR(50)  NOT NULL UNIQUE,
    description   VARCHAR(255),
    base_price    DECIMAL(10,2) NOT NULL,
    max_occupancy INT NOT NULL,

    CONSTRAINT chk_price CHECK (base_price > 0),
    CONSTRAINT chk_occ   CHECK (max_occupancy > 0)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 4. ROOMS
-- ------------------------------------------------------------
CREATE TABLE rooms (
    room_id       INT AUTO_INCREMENT PRIMARY KEY,
    room_number   VARCHAR(10) NOT NULL UNIQUE,
    room_type_id  INT NOT NULL,
    floor_number  INT NOT NULL,
    status        ENUM('Available','Occupied','Maintenance','Reserved')
                  NOT NULL DEFAULT 'Available',

    CONSTRAINT fk_rooms_type
        FOREIGN KEY (room_type_id) REFERENCES room_types(room_type_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 5. RESERVATIONS
-- ------------------------------------------------------------
CREATE TABLE reservations (
    reservation_id  INT AUTO_INCREMENT PRIMARY KEY,
    guest_id        INT NOT NULL,
    room_id         INT NOT NULL,
    staff_id        INT,
    check_in_date   DATE NOT NULL,
    check_out_date  DATE NOT NULL,
    num_guests      INT NOT NULL DEFAULT 1,
    status          ENUM('Pending','Confirmed','CheckedIn','CheckedOut','Cancelled')
                    NOT NULL DEFAULT 'Pending',
    total_amount    DECIMAL(10,2) NOT NULL,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_res_guest FOREIGN KEY (guest_id) REFERENCES guests(guest_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_res_room  FOREIGN KEY (room_id)  REFERENCES rooms(room_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_res_staff FOREIGN KEY (staff_id) REFERENCES staff(staff_id)
        ON UPDATE CASCADE ON DELETE SET NULL,

    CONSTRAINT chk_dates     CHECK (check_out_date > check_in_date),
    CONSTRAINT chk_num_guest CHECK (num_guests > 0),
    CONSTRAINT chk_total     CHECK (total_amount >= 0)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 6. PAYMENTS
-- ------------------------------------------------------------
CREATE TABLE payments (
    payment_id      INT AUTO_INCREMENT PRIMARY KEY,
    reservation_id  INT NOT NULL,
    amount          DECIMAL(10,2) NOT NULL,
    payment_method  ENUM('Cash','Card','EFT','Mobile Money') NOT NULL,
    payment_date    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    payment_status  ENUM('Pending','Completed','Failed','Refunded')
                    NOT NULL DEFAULT 'Pending',

    CONSTRAINT fk_pay_res FOREIGN KEY (reservation_id)
        REFERENCES reservations(reservation_id)
        ON UPDATE CASCADE ON DELETE CASCADE,

    CONSTRAINT chk_amount CHECK (amount > 0)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 7. MAINTENANCE
-- ------------------------------------------------------------
CREATE TABLE maintenance (
    maint_id        VARCHAR(20) PRIMARY KEY,
    room_id         INT NOT NULL,
    maint_type      VARCHAR(50)  NOT NULL,
    description     VARCHAR(255),
    reported_date   DATE NOT NULL,
    staff_assigned  VARCHAR(100),
    status          ENUM('Pending','In Progress','Completed','Cancelled')
                    NOT NULL DEFAULT 'Pending',

    CONSTRAINT fk_maint_room FOREIGN KEY (room_id) REFERENCES rooms(room_id)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- Indexes for search operations
-- ------------------------------------------------------------
CREATE INDEX idx_guest_lastname ON guests(last_name);
CREATE INDEX idx_room_status    ON rooms(status);
CREATE INDEX idx_res_dates      ON reservations(check_in_date, check_out_date);
CREATE INDEX idx_res_status     ON reservations(status);
CREATE INDEX idx_maint_room     ON maintenance(room_id);
CREATE INDEX idx_maint_status   ON maintenance(status);

-- ============================================================
--  SAMPLE DATA
-- ============================================================

-- Passwords are stored as SHA-256 hashes, never in readable form.
-- The values below correspond to:
--   admin.mgr / admin123
--   r.mabasa  / staff123
INSERT INTO staff (username, password_hash, full_name, role, email, phone) VALUES
('admin.mgr', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Thandiwe Nemukula', 'Manager',      'thandiwe@hotel.co.za', '0821234567'),
('r.mabasa',  '10176e7b7b24d317acfcf8d2064cfd2f24e154f7b5a96603077d5ef813d6a6b6', 'Rendani Mabasa',    'Receptionist', 'rendani@hotel.co.za',  '0827654321');

INSERT INTO guests (first_name, last_name, email, phone, id_number, address) VALUES
('Lindiwe', 'Khoza',   'lindiwe.khoza@gmail.com', '0731112222', '9905125800081', '12 Church St, Thohoyandou'),
('Sipho',   'Ndlovu',  'sipho.ndlovu@gmail.com',  '0739998888', '0203155900082', '45 Baobab Rd, Polokwane'),
('Amanda',  'Van Wyk', 'amanda.vw@gmail.com',     '0821119999', '9711220100083', '8 Vine Ave, Johannesburg');

INSERT INTO room_types (type_name, description, base_price, max_occupancy) VALUES
('Single', 'Single bed, en-suite bathroom',       650.00, 1),
('Double', 'Two single beds or one queen bed',    950.00, 2),
('Suite',  'Separate lounge area, king bed',     1800.00, 3),
('Deluxe', 'Suite with balcony and mini-bar',    2500.00, 4);

INSERT INTO rooms (room_number, room_type_id, floor_number, status) VALUES
('101', 1, 1, 'Available'),
('102', 1, 1, 'Available'),
('201', 2, 2, 'Available'),
('202', 2, 2, 'Available'),
('301', 3, 3, 'Available'),
('401', 4, 4, 'Maintenance');

-- Future-dated bookings so the system can be demonstrated and tested.
INSERT INTO reservations (guest_id, room_id, staff_id, check_in_date, check_out_date, num_guests, status, total_amount) VALUES
(1, 3, 2, '2026-09-01', '2026-09-04', 2, 'Confirmed', 2850.00),
(2, 4, 2, '2026-09-05', '2026-09-07', 2, 'Confirmed', 1900.00),
(3, 5, 1, '2026-09-10', '2026-09-12', 1, 'Confirmed', 3600.00);

INSERT INTO payments (reservation_id, amount, payment_method, payment_status) VALUES
(1, 2850.00, 'Card', 'Completed'),
(2, 950.00,  'Cash', 'Completed'),
(3, 3600.00, 'EFT',  'Pending');

INSERT INTO maintenance (maint_id, room_id, maint_type, description, reported_date, staff_assigned, status) VALUES
('MNT10001', 6, 'Plumbing', 'Bathroom tap leaking, shower head blocked.', '2026-08-05', 'Cleanic Maintenance', 'In Progress'),
('MNT10002', 4, 'Painting', 'Scratches on bedroom wall need repainting.', '2026-08-09', 'Housekeeping',        'Pending');
