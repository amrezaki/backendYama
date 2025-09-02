-- MySQL Connection Test for yamaDB
-- Run this to verify your MySQL connection and database setup

-- 1. Test basic MySQL connection
SELECT 'MySQL Connection Test' as test_name, 'SUCCESS' as status;

-- 2. Check if yamaDB database exists
SELECT 
    CASE 
        WHEN COUNT(*) > 0 THEN 'yamaDB database exists'
        ELSE 'yamaDB database NOT found'
    END as database_status
FROM information_schema.schemata 
WHERE schema_name = 'yamaDB';

-- 3. Switch to yamaDB and check tables
USE yamaDB;

SELECT 
    'Tables in yamaDB' as info,
    table_name,
    table_rows
FROM information_schema.tables 
WHERE table_schema = 'yamaDB';

-- 4. Test data access
SELECT 
    'Users count' as metric,
    COUNT(*) as value
FROM users;

SELECT 
    'Products count' as metric,
    COUNT(*) as value
FROM products;

-- 5. Test foreign key relationship
SELECT 
    'Products with valid creators' as test,
    COUNT(*) as count
FROM products p
JOIN users u ON p.created_by = u.id;

-- 6. Check sample data integrity
SELECT 
    'Sample user data' as info,
    username,
    email,
    role
FROM users 
LIMIT 3;

SELECT 
    'Sample product data' as info,
    name,
    price,
    category
FROM products 
LIMIT 3;

-- 7. Test application connection parameters
SELECT 
    'Connection Parameters' as info,
    'localhost' as host,
    '3306' as port,
    'yamaDB' as database,
    'root' as username;

-- 8. Check MySQL version and settings
SELECT 
    'MySQL Version' as info,
    VERSION() as version;

-- 9. Test timezone settings
SELECT 
    'Timezone' as info,
    @@global.time_zone as global_timezone,
    @@session.time_zone as session_timezone; 