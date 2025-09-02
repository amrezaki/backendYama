-- Connect to yamaDB and verify setup
-- Run this in phpMyAdmin SQL tab or MySQL command line

-- Check if yamaDB exists
SHOW DATABASES LIKE 'yamaDB';

-- Use yamaDB database
USE yamaDB;

-- Check if tables exist
SHOW TABLES;

-- Check users table structure
DESCRIBE users;

-- Check products table structure
DESCRIBE products;

-- Count records in each table
SELECT 'Users' as table_name, COUNT(*) as record_count FROM users
UNION ALL
SELECT 'Products' as table_name, COUNT(*) as record_count FROM products;

-- Show sample data
SELECT 'Users Sample Data:' as info;
SELECT id, username, email, role, enabled FROM users LIMIT 5;

SELECT 'Products Sample Data:' as info;
SELECT id, name, price, category, stock_quantity FROM products LIMIT 5;

-- Check database size
SELECT 
    table_name,
    ROUND(((data_length + index_length) / 1024 / 1024), 2) AS 'Size (MB)',
    table_rows
FROM information_schema.tables 
WHERE table_schema = 'yamaDB'
ORDER BY (data_length + index_length) DESC; 