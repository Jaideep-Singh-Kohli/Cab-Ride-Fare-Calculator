CREATE DATABASE IF NOT EXISTS cab_booking;
USE cab_booking;

CREATE TABLE IF NOT EXISTS customers (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(15) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS drivers (
    driver_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    cab_number VARCHAR(20) NOT NULL UNIQUE,
    available BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS trips (
    trip_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT NOT NULL,
    driver_id INT NOT NULL,
    pickup VARCHAR(100) NOT NULL,
    destination VARCHAR(100) NOT NULL,
    distance DOUBLE NOT NULL,
    fare DOUBLE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'BOOKED',
    booking_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
    FOREIGN KEY (driver_id) REFERENCES drivers(driver_id)
);

-- Optional sample data
INSERT INTO customers (name, phone) VALUES
('Rahul', '9876543210'),
('Neha', '9876501234');

INSERT INTO drivers (name, cab_number, available) VALUES
('Amit', 'PB65AB1234', TRUE),
('Ravi', 'PB65CD5678', TRUE);
