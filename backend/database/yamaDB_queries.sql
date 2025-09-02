-- yamaDB Useful Queries for phpMyAdmin
-- Copy and paste these queries into phpMyAdmin SQL tab

USE yamaDB;

-- =============================================
-- USER MANAGEMENT QUERIES
-- =============================================

-- 1. View all users with their details
SELECT 
    id,
    username,
    email,
    CONCAT(first_name, ' ', last_name) as full_name,
    role,
    CASE WHEN enabled = 1 THEN 'Active' ELSE 'Inactive' END as status,
    created_at
FROM users 
ORDER BY created_at DESC;

-- 2. Count users by role
SELECT 
    role,
    COUNT(*) as user_count,
    SUM(CASE WHEN enabled = 1 THEN 1 ELSE 0 END) as active_users
FROM users 
GROUP BY role;

-- 3. Find users created in the last 30 days
SELECT username, email, role, created_at
FROM users 
WHERE created_at >= DATE_SUB(NOW(), INTERVAL 30 DAY)
ORDER BY created_at DESC;

-- 4. Find inactive users
SELECT username, email, role, created_at
FROM users 
WHERE enabled = 0;

-- =============================================
-- PRODUCT MANAGEMENT QUERIES
-- =============================================

-- 5. View all products with creator information
SELECT 
    p.id,
    p.name,
    p.price,
    p.stock_quantity,
    p.category,
    u.username as created_by,
    CASE WHEN p.active = 1 THEN 'Active' ELSE 'Inactive' END as status,
    p.created_at
FROM products p 
LEFT JOIN users u ON p.created_by = u.id 
ORDER BY p.created_at DESC;

-- 6. Find products by category
SELECT 
    name,
    price,
    stock_quantity,
    created_at
FROM products 
WHERE category = 'Electronics' AND active = 1
ORDER BY price DESC;

-- 7. Find low stock products (less than 20 items)
SELECT 
    name,
    category,
    stock_quantity,
    price
FROM products 
WHERE stock_quantity < 20 AND active = 1
ORDER BY stock_quantity ASC;

-- 8. Find expensive products (over $500)
SELECT 
    name,
    category,
    price,
    stock_quantity
FROM products 
WHERE price > 500 AND active = 1
ORDER BY price DESC;

-- 9. Get product statistics by category
SELECT 
    category,
    COUNT(*) as product_count,
    AVG(price) as avg_price,
    MIN(price) as min_price,
    MAX(price) as max_price,
    SUM(stock_quantity) as total_stock
FROM products 
WHERE active = 1
GROUP BY category
ORDER BY product_count DESC;

-- 10. Find products created by specific user
SELECT 
    p.name,
    p.price,
    p.stock_quantity,
    p.category,
    p.created_at
FROM products p
JOIN users u ON p.created_by = u.id
WHERE u.username = 'admin' AND p.active = 1
ORDER BY p.created_at DESC;

-- =============================================
-- ANALYTICS QUERIES
-- =============================================

-- 11. Total inventory value
SELECT 
    COUNT(*) as total_products,
    SUM(stock_quantity) as total_items,
    SUM(price * stock_quantity) as total_value
FROM products 
WHERE active = 1;

-- 12. Products added in the last 7 days
SELECT 
    name,
    category,
    price,
    created_at
FROM products 
WHERE created_at >= DATE_SUB(NOW(), INTERVAL 7 DAY)
ORDER BY created_at DESC;

-- 13. Category distribution
SELECT 
    category,
    COUNT(*) as product_count,
    ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM products WHERE active = 1), 2) as percentage
FROM products 
WHERE active = 1
GROUP BY category
ORDER BY product_count DESC;

-- 14. User activity (users who created products)
SELECT 
    u.username,
    u.email,
    COUNT(p.id) as products_created,
    SUM(p.stock_quantity) as total_stock_managed
FROM users u
LEFT JOIN products p ON u.id = p.created_by
WHERE p.active = 1 OR p.id IS NULL
GROUP BY u.id, u.username, u.email
ORDER BY products_created DESC;

-- =============================================
-- MAINTENANCE QUERIES
-- =============================================

-- 15. Find orphaned products (no creator)
SELECT 
    id,
    name,
    category,
    created_at
FROM products 
WHERE created_by IS NULL AND active = 1;

-- 16. Find duplicate usernames (should be none due to unique constraint)
SELECT username, COUNT(*) as count
FROM users 
GROUP BY username 
HAVING COUNT(*) > 1;

-- 17. Find duplicate emails (should be none due to unique constraint)
SELECT email, COUNT(*) as count
FROM users 
GROUP BY email 
HAVING COUNT(*) > 1;

-- 18. Database size information
SELECT 
    table_name,
    ROUND(((data_length + index_length) / 1024 / 1024), 2) AS 'Size (MB)',
    table_rows
FROM information_schema.tables 
WHERE table_schema = 'yamaDB'
ORDER BY (data_length + index_length) DESC;

-- =============================================
-- SAMPLE DATA INSERTION (if needed)
-- =============================================

-- 19. Add a new test user
INSERT INTO users (username, email, password, first_name, last_name, role, enabled) 
VALUES ('test_user', 'test@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'Test', 'User', 'USER', 1);

-- 20. Add a new test product
INSERT INTO products (name, description, price, stock_quantity, category, image_url, created_by, active) 
VALUES ('Test Product', 'This is a test product', 99.99, 10, 'Test', 'https://example.com/test.jpg', 1, 1); 