CREATE DATABASE IF NOT EXISTS deniz_bilet_db;
USE deniz_bilet_db;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS sea_trips;
DROP TABLE IF EXISTS users;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    phone VARCHAR(30) NOT NULL
);

CREATE TABLE sea_trips (
    trip_id INT AUTO_INCREMENT PRIMARY KEY,
    company_name VARCHAR(100) NOT NULL,
    vessel_name VARCHAR(100) NOT NULL,
    origin_port VARCHAR(100) NOT NULL,
    destination_port VARCHAR(100) NOT NULL,
    departure_date DATE NOT NULL,
    departure_time VARCHAR(10) NOT NULL,
    ticket_price DOUBLE NOT NULL,
    total_seats INT NOT NULL
);

CREATE TABLE bookings (
    booking_id INT AUTO_INCREMENT PRIMARY KEY,
    trip_id INT NOT NULL,
    user_id INT NOT NULL,
    seat_number INT NOT NULL,
    pnr_code VARCHAR(20) NOT NULL UNIQUE,
    FOREIGN KEY (trip_id) REFERENCES sea_trips(trip_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    UNIQUE (trip_id, seat_number)
);

-- إنشاء جدول مساعد للأيام من 2026-12-20 إلى 2026-12-31 (متوافق مع كل نسخ MySQL 8)
CREATE TEMPORARY TABLE tmp_dates (d DATE PRIMARY KEY);
INSERT INTO tmp_dates (d) VALUES
('2026-12-20'), ('2026-12-21'), ('2026-12-22'), ('2026-12-23'),
('2026-12-24'), ('2026-12-25'), ('2026-12-26'), ('2026-12-27'),
('2026-12-28'), ('2026-12-29'), ('2026-12-30'), ('2026-12-31');

-- جدول مؤقت للرحلات الـ 16 الأساسية
CREATE TEMPORARY TABLE tmp_base_trips (
    company_name VARCHAR(100),
    vessel_name VARCHAR(100),
    origin_port VARCHAR(100),
    destination_port VARCHAR(100),
    departure_time VARCHAR(10),
    ticket_price DOUBLE,
    total_seats INT
);

INSERT INTO tmp_base_trips VALUES
-- Istanbul -> Bursa
('Mavi Deniz', 'Ege Yildizi', 'Istanbul', 'Bursa', '08:30', 420.0, 20),
('IDO Hizli', 'Marmara Ekspres', 'Istanbul', 'Bursa', '11:00', 450.0, 20),
('BUDO', 'Uludag', 'Istanbul', 'Bursa', '15:30', 390.0, 20),
('Mavi Deniz', 'Bosphorus Star', 'Istanbul', 'Bursa', '19:45', 460.0, 20),

-- Bursa -> Istanbul
('BUDO', 'Nilufer', 'Bursa', 'Istanbul', '08:00', 390.0, 20),
('Mavi Deniz', 'Ege Yildizi', 'Bursa', 'Istanbul', '12:15', 430.0, 20),
('IDO Hizli', 'Marmara Ekspres', 'Bursa', 'Istanbul', '16:00', 450.0, 20),
('Mavi Deniz', 'Bosphorus Star', 'Bursa', 'Istanbul', '20:30', 460.0, 20),

-- Izmir -> Bodrum
('Ege Feribot', 'Kordon', 'Izmir', 'Bodrum', '09:00', 650.0, 20),
('Mavi Deniz', 'Alsancak', 'Izmir', 'Bodrum', '12:30', 690.0, 20),
('Bodrum Ekspres', 'Halikarnas', 'Izmir', 'Bodrum', '16:15', 620.0, 20),
('Ege Feribot', 'Smyrna', 'Izmir', 'Bodrum', '19:00', 710.0, 20),

-- Bodrum -> Izmir
('Bodrum Ekspres', 'Halikarnas', 'Bodrum', 'Izmir', '08:45', 620.0, 20),
('Ege Feribot', 'Kordon', 'Bodrum', 'Izmir', '13:00', 650.0, 20),
('Mavi Deniz', 'Alsancak', 'Bodrum', 'Izmir', '17:00', 690.0, 20),
('Ege Feribot', 'Smyrna', 'Bodrum', 'Izmir', '20:15', 710.0, 20);

-- تعبئة sea_trips لكل الأيام من 20 إلى 31 (192 رحلة)
INSERT INTO sea_trips (
    company_name, vessel_name, origin_port, destination_port,
    departure_date, departure_time, ticket_price, total_seats
)
SELECT
    b.company_name, b.vessel_name, b.origin_port, b.destination_port,
    d.d, b.departure_time, b.ticket_price, b.total_seats
FROM tmp_base_trips b
CROSS JOIN tmp_dates d;

DROP TEMPORARY TABLE tmp_dates;
DROP TEMPORARY TABLE tmp_base_trips;

-- تحقق سريع من عدد الرحلات لكل يوم
SELECT departure_date, COUNT(*) AS trips_per_day
FROM sea_trips
GROUP BY departure_date
ORDER BY departure_date;
