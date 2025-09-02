-- Database Initialization Script (MySQL)
-- This script sets up the complete database with schema and sample data

-- Create database if it doesn't exist
CREATE DATABASE IF NOT EXISTS backend_db;
USE backend_db;

-- Drop existing tables if they exist (for clean initialization)
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS users;

-- Create Users table
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    role ENUM('USER', 'ADMIN') DEFAULT 'USER',
    enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Create Products table
CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    stock_quantity INT NOT NULL,
    category VARCHAR(50),
    image_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT,
    active BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL
);

-- Create indexes for better performance
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_products_name ON products(name);
CREATE INDEX idx_products_category ON products(category);
CREATE INDEX idx_products_created_by ON products(created_by);
CREATE INDEX idx_products_active ON products(active);

-- Insert sample users (passwords are BCrypt hashed - "password123")
INSERT INTO users (username, email, password, first_name, last_name, role, enabled) VALUES
('admin', 'admin@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'Admin', 'User', 'ADMIN', true),
('john_doe', 'john.doe@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'John', 'Doe', 'USER', true),
('jane_smith', 'jane.smith@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'Jane', 'Smith', 'USER', true),
('bob_wilson', 'bob.wilson@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'Bob', 'Wilson', 'USER', true);

-- Insert sample products
INSERT INTO products (name, description, price, stock_quantity, category, image_url, created_by, active) VALUES
('iPhone 15 Pro', 'Latest iPhone with advanced camera system and A17 Pro chip', 999.99, 50, 'Electronics', 'https://example.com/iphone15pro.jpg', 1, true),
('MacBook Air M2', 'Lightweight laptop with M2 chip and all-day battery life', 1199.99, 30, 'Electronics', 'https://example.com/macbook-air-m2.jpg', 1, true),
('Samsung Galaxy S24', 'Android flagship with AI features and excellent camera', 899.99, 40, 'Electronics', 'https://example.com/galaxy-s24.jpg', 2, true),
('Nike Air Max 270', 'Comfortable running shoes with Air Max technology', 129.99, 100, 'Sports', 'https://example.com/nike-air-max-270.jpg', 2, true),
('Adidas Ultraboost 22', 'Premium running shoes with Boost midsole', 179.99, 75, 'Sports', 'https://example.com/adidas-ultraboost-22.jpg', 3, true),
('Sony WH-1000XM5', 'Wireless noise-canceling headphones', 349.99, 25, 'Electronics', 'https://example.com/sony-wh1000xm5.jpg', 3, true),
('Apple Watch Series 9', 'Smartwatch with health monitoring features', 399.99, 60, 'Electronics', 'https://example.com/apple-watch-series-9.jpg', 1, true),
('Canon EOS R6', 'Full-frame mirrorless camera for professionals', 2499.99, 15, 'Electronics', 'https://example.com/canon-eos-r6.jpg', 4, true),
('Yoga Mat Premium', 'Non-slip yoga mat for home workouts', 49.99, 200, 'Sports', 'https://example.com/yoga-mat-premium.jpg', 4, true),
('Wireless Charger', 'Fast wireless charging pad for smartphones', 29.99, 150, 'Electronics', 'https://example.com/wireless-charger.jpg', 2, true);

-- Display confirmation
SELECT 'Database initialized successfully!' as status;
SELECT COUNT(*) as user_count FROM users;
SELECT COUNT(*) as product_count FROM products; 