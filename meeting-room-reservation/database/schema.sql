-- Meeting Room Reservation System Database Schema
-- MySQL Database

-- Create database
CREATE DATABASE IF NOT EXISTS room_reservation;
USE room_reservation;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100),
    full_name VARCHAR(100),
    role ENUM('USER', 'ADMIN') DEFAULT 'USER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Rooms table
-- Room types: SMALL (4-6 persons), MEDIUM (6-12 persons), LARGE (12-25 persons)
CREATE TABLE IF NOT EXISTS rooms (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    room_type ENUM('SMALL', 'MEDIUM', 'LARGE') NOT NULL,
    capacity INT NOT NULL,
    has_whiteboard BOOLEAN DEFAULT TRUE,
    has_projector BOOLEAN DEFAULT TRUE,
    has_video_conference BOOLEAN DEFAULT FALSE,
    has_microphone BOOLEAN DEFAULT FALSE,
    has_presentation_screen BOOLEAN DEFAULT FALSE,
    description TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Reservations table
CREATE TABLE IF NOT EXISTS reservations (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    room_id INT NOT NULL,
    title VARCHAR(200),
    reservation_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    status ENUM('ACTIVE', 'CANCELLED', 'COMPLETED') DEFAULT 'ACTIVE',
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE
);

-- Index for faster availability queries
CREATE INDEX idx_reservation_date_room ON reservations(reservation_date, room_id, status);
CREATE INDEX idx_reservation_user ON reservations(user_id);

-- Insert default admin user (password: admin123)
INSERT INTO users (username, password, email, full_name, role) VALUES
('admin', 'admin123', 'admin@company.com', 'System Administrator', 'ADMIN');

-- Insert sample rooms according to the PDF specifications
-- SMALL rooms: 4-6 persons, whiteboard + projector
INSERT INTO rooms (name, room_type, capacity, has_whiteboard, has_projector, has_video_conference, has_microphone, has_presentation_screen, description) VALUES
('Salle A101', 'SMALL', 4, TRUE, TRUE, FALSE, FALSE, FALSE, 'Petite salle de reunion - 4 personnes'),
('Salle A102', 'SMALL', 6, TRUE, TRUE, FALSE, FALSE, FALSE, 'Petite salle de reunion - 6 personnes'),
('Salle A103', 'SMALL', 5, TRUE, TRUE, FALSE, FALSE, FALSE, 'Petite salle de reunion - 5 personnes');

-- MEDIUM rooms: 6-12 persons, whiteboard + projector + video conference
INSERT INTO rooms (name, room_type, capacity, has_whiteboard, has_projector, has_video_conference, has_microphone, has_presentation_screen, description) VALUES
('Salle B201', 'MEDIUM', 8, TRUE, TRUE, TRUE, FALSE, FALSE, 'Salle moyenne avec videoconference - 8 personnes'),
('Salle B202', 'MEDIUM', 10, TRUE, TRUE, TRUE, FALSE, FALSE, 'Salle moyenne avec videoconference - 10 personnes'),
('Salle B203', 'MEDIUM', 12, TRUE, TRUE, TRUE, FALSE, FALSE, 'Salle moyenne avec videoconference - 12 personnes');

-- LARGE rooms: 12-25 persons, all equipment
INSERT INTO rooms (name, room_type, capacity, has_whiteboard, has_projector, has_video_conference, has_microphone, has_presentation_screen, description) VALUES
('Salle C301', 'LARGE', 15, TRUE, TRUE, TRUE, TRUE, TRUE, 'Grande salle de conference - 15 personnes'),
('Salle C302', 'LARGE', 20, TRUE, TRUE, TRUE, TRUE, TRUE, 'Grande salle de conference - 20 personnes'),
('Salle C303', 'LARGE', 25, TRUE, TRUE, TRUE, TRUE, TRUE, 'Grande salle de conference - 25 personnes');

-- Insert a sample user (password: user123)
INSERT INTO users (username, password, email, full_name, role) VALUES
('user', 'user123', 'user@company.com', 'Regular User', 'USER');
