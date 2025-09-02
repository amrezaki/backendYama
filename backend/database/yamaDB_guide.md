# yamaDB Setup Guide for phpMyAdmin

This guide will help you create and set up the `yamaDB` database using phpMyAdmin.

## 🚀 Quick Setup Steps

### Step 1: Access phpMyAdmin
1. **Start XAMPP/WAMP/MAMP**
   - Open XAMPP Control Panel
   - Start **Apache** and **MySQL** services

2. **Open phpMyAdmin**
   - Go to: `http://localhost/phpmyadmin`
   - Login with: `root` (no password)

### Step 2: Create yamaDB Database
1. **Create New Database**
   - Click **"New"** in the left sidebar
   - Enter database name: `yamaDB`
   - Select collation: `utf8mb4_unicode_ci`
   - Click **"Create"**

### Step 3: Import Database Structure and Data
1. **Import SQL File**
   - Select the `yamaDB` database from the left sidebar
   - Click **"Import"** tab
   - Click **"Choose File"**
   - Select: `database/yamaDB_setup.sql`
   - Click **"Go"** to import

## 📊 Database Structure

### Users Table
| Column | Type | Description |
|--------|------|-------------|
| id | BIGINT | Primary key, auto-increment |
| username | VARCHAR(50) | Unique username |
| email | VARCHAR(255) | Unique email address |
| password | VARCHAR(255) | BCrypt hashed password |
| first_name | VARCHAR(100) | User's first name |
| last_name | VARCHAR(100) | User's last name |
| role | ENUM('USER','ADMIN') | User role |
| enabled | BOOLEAN | Account status |
| created_at | TIMESTAMP | Creation timestamp |
| updated_at | TIMESTAMP | Last update timestamp |

### Products Table
| Column | Type | Description |
|--------|------|-------------|
| id | BIGINT | Primary key, auto-increment |
| name | VARCHAR(100) | Product name |
| description | TEXT | Product description |
| price | DECIMAL(10,2) | Product price |
| stock_quantity | INT | Available stock |
| category | VARCHAR(50) | Product category |
| image_url | VARCHAR(500) | Product image URL |
| created_at | TIMESTAMP | Creation timestamp |
| updated_at | TIMESTAMP | Last update timestamp |
| created_by | BIGINT | Foreign key to users table |
| active | BOOLEAN | Product status |

## 🔍 Sample Data Included

### Users (4 records)
| Username | Email | Role | Password |
|----------|-------|------|----------|
| admin | admin@example.com | ADMIN | password123 |
| john_doe | john.doe@example.com | USER | password123 |
| jane_smith | jane.smith@example.com | USER | password123 |
| bob_wilson | bob.wilson@example.com | USER | password123 |

### Products (10 records)
- **Electronics**: iPhone 15 Pro, MacBook Air M2, Samsung Galaxy S24, Sony WH-1000XM5, Apple Watch Series 9, Canon EOS R6, Wireless Charger
- **Sports**: Nike Air Max 270, Adidas Ultraboost 22, Yoga Mat Premium

## 🔧 Application Configuration

The application has been updated to use `yamaDB`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/yamaDB?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
```

## 📋 Useful phpMyAdmin Queries

### View All Users
```sql
SELECT id, username, email, CONCAT(first_name, ' ', last_name) as full_name, role, created_at 
FROM users 
ORDER BY created_at DESC;
```

### View All Products
```sql
SELECT p.id, p.name, p.price, p.stock_quantity, p.category, u.username as created_by 
FROM products p 
LEFT JOIN users u ON p.created_by = u.id 
ORDER BY p.created_at DESC;
```

### Find Low Stock Products
```sql
SELECT name, category, stock_quantity, price 
FROM products 
WHERE stock_quantity < 20 AND active = 1 
ORDER BY stock_quantity ASC;
```

### Product Statistics by Category
```sql
SELECT 
    category,
    COUNT(*) as product_count,
    AVG(price) as avg_price,
    SUM(stock_quantity) as total_stock
FROM products 
WHERE active = 1
GROUP BY category
ORDER BY product_count DESC;
```

## 🛠️ Troubleshooting

### Common Issues

1. **Database not found**
   - Ensure MySQL service is running
   - Check if `yamaDB` database exists
   - Verify database name spelling

2. **Import fails**
   - Check file size limits in phpMyAdmin
   - Verify SQL syntax
   - Ensure database exists before import

3. **Connection refused**
   - Start MySQL service
   - Check MySQL port (3306)
   - Verify credentials in application.properties

### Verification Queries

```sql
-- Check if database exists
SHOW DATABASES LIKE 'yamaDB';

-- Check if tables exist
USE yamaDB;
SHOW TABLES;

-- Check user count
SELECT COUNT(*) as user_count FROM users;

-- Check product count
SELECT COUNT(*) as product_count FROM products;
```

## 📈 Next Steps

1. **Test the Application**
   - Start your Spring Boot application
   - Verify it connects to `yamaDB`

2. **Explore phpMyAdmin**
   - Browse tables and data
   - Run queries from `yamaDB_queries.sql`
   - Export data as needed

3. **Customize Data**
   - Add new users and products
   - Modify existing data
   - Create custom queries

## 🔐 Security Notes

- **Change default passwords** in production
- **Use strong MySQL root password**
- **Limit phpMyAdmin access** to trusted IPs
- **Regular backups** using phpMyAdmin export

Your `yamaDB` database is now ready to use with phpMyAdmin! 