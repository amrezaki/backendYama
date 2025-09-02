-- Sample Data for Backend Application (MySQL)
-- This file contains sample data to populate the database

USE backend_db;

-- Insert sample users (passwords are BCrypt hashed)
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