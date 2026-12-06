-- ================================================================
-- Database Schema for Chitkara University Programming in Java Project
-- Restaurant Billing and Table Management System
-- ================================================================

CREATE DATABASE IF NOT EXISTS restaurant_db;
USE restaurant_db;

-- 1. Tables Table
DROP TABLE IF EXISTS bills;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS menu_items;
DROP TABLE IF EXISTS tables;

CREATE TABLE tables (
    table_id INT PRIMARY KEY AUTO_INCREMENT,
    table_number INT UNIQUE NOT NULL,
    capacity INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE'
);

-- 2. Menu Items Table
CREATE TABLE menu_items (
    item_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    is_available BOOLEAN DEFAULT TRUE
);

-- 3. Customers Table
CREATE TABLE customers (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    customer_type VARCHAR(20) DEFAULT 'REGULAR',
    loyalty_points INT DEFAULT 0
);

-- 4. Orders Table
CREATE TABLE orders (
    order_id INT PRIMARY KEY AUTO_INCREMENT,
    table_number INT NOT NULL,
    customer_id INT,
    order_status VARCHAR(20) DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (table_number) REFERENCES tables(table_number) ON UPDATE CASCADE,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON DELETE SET NULL
);

-- 5. Order Items Table
CREATE TABLE order_items (
    order_item_id INT PRIMARY KEY AUTO_INCREMENT,
    order_id INT NOT NULL,
    item_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
    FOREIGN KEY (item_id) REFERENCES menu_items(item_id)
);

-- 6. Bills Table
CREATE TABLE bills (
    bill_id INT PRIMARY KEY AUTO_INCREMENT,
    order_id INT NOT NULL,
    subtotal DECIMAL(10, 2) NOT NULL,
    discount_type VARCHAR(50) DEFAULT 'NONE',
    discount_amount DECIMAL(10, 2) DEFAULT 0.00,
    tax_amount DECIMAL(10, 2) NOT NULL,
    final_amount DECIMAL(10, 2) NOT NULL,
    payment_status VARCHAR(20) DEFAULT 'PAID',
    payment_method VARCHAR(30) DEFAULT 'CASH',
    billed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(order_id)
);

-- ================================================================
-- Seed Data for Initial Restaurant Setup
-- ================================================================

-- Seed Dining Tables
INSERT INTO tables (table_number, capacity, status) VALUES
(1, 2, 'AVAILABLE'),
(2, 2, 'AVAILABLE'),
(3, 4, 'AVAILABLE'),
(4, 4, 'AVAILABLE'),
(5, 6, 'AVAILABLE'),
(6, 8, 'AVAILABLE');

-- Seed Menu Items across multiple categories
INSERT INTO menu_items (name, category, price, is_available) VALUES
('Paneer Tikka', 'Starter', 240.00, TRUE),
('Crispy Corn', 'Starter', 180.00, TRUE),
('Chicken Wings', 'Starter', 290.00, TRUE),
('Dal Makhani', 'Main Course', 280.00, TRUE),
('Butter Paneer Masala', 'Main Course', 320.00, TRUE),
('Kadhai Chicken', 'Main Course', 380.00, TRUE),
('Garlic Naan', 'Breads', 60.00, TRUE),
('Tandoori Roti', 'Breads', 30.00, TRUE),
('Jeera Rice', 'Rice', 160.00, TRUE),
('Gulab Jamun (2 pcs)', 'Dessert', 90.00, TRUE),
('Brownie with Ice Cream', 'Dessert', 180.00, TRUE),
('Fresh Lime Soda', 'Beverage', 80.00, TRUE),
('Cold Coffee', 'Beverage', 120.00, TRUE),
('Masala Chai', 'Beverage', 40.00, TRUE);

-- Seed Customers
INSERT INTO customers (name, phone, customer_type, loyalty_points) VALUES
('Aarav Sharma', '9876543210', 'REGULAR', 50),
('Diya Patel', '9812345678', 'VIP', 250),
('Rohan Verma', '9988776655', 'REGULAR', 0),
('Simran Kaur', '9765432109', 'VIP', 400);
