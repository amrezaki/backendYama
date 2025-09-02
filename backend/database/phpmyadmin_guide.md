# phpMyAdmin Setup Guide

This guide will help you set up and use phpMyAdmin to manage your MySQL database for the Backend Application.

## 🚀 Quick Setup

### Option 1: Using XAMPP (Recommended for Windows)

1. **Download and Install XAMPP**
   - Go to [https://www.apachefriends.org/](https://www.apachefriends.org/)
   - Download XAMPP for Windows
   - Install with default settings

2. **Start Services**
   - Open XAMPP Control Panel
   - Start **Apache** and **MySQL** services
   - phpMyAdmin will be available at: `http://localhost/phpmyadmin`

3. **Import Database**
   - Open phpMyAdmin in your browser
   - Click **"New"** to create a new database
   - Enter database name: `backend_db`
   - Click **"Create"**
   - Click **"Import"** tab
   - Choose file: `database/phpmyadmin_setup.sql`
   - Click **"Go"** to import

### Option 2: Using WAMP (Windows)

1. **Download and Install WAMP**
   - Go to [https://www.wampserver.com/](https://www.wampserver.com/)
   - Download and install WAMP
   - Start WAMP services

2. **Access phpMyAdmin**
   - Open: `http://localhost/phpmyadmin`
   - Import the SQL file as described above

### Option 3: Using MAMP (macOS)

1. **Download and Install MAMP**
   - Go to [https://www.mamp.info/](https://www.mamp.info/)
   - Download and install MAMP
   - Start MAMP services

2. **Access phpMyAdmin**
   - Open: `http://localhost:8888/phpMyAdmin`
   - Import the SQL file as described above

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

## 🔍 Useful phpMyAdmin Queries

### 1. View All Users
```sql
SELECT id, username, email, first_name, last_name, role, enabled, created_at 
FROM users 
ORDER BY created_at DESC;
```

### 2. View All Products with Creator Info
```sql
SELECT p.id, p.name, p.price, p.stock_quantity, p.category, 
       u.username as created_by, p.created_at
FROM products p 
LEFT JOIN users u ON p.created_by = u.id 
WHERE p.active = 1
ORDER BY p.created_at DESC;
```

### 3. Find Products by Category
```sql
SELECT * FROM products 
WHERE category = 'Electronics' AND active = 1;
```

### 4. Find Low Stock Products
```sql
SELECT * FROM products 
WHERE stock_quantity < 20 AND active = 1;
```

### 5. Get User Statistics
```sql
SELECT 
    role,
    COUNT(*) as user_count,
    SUM(CASE WHEN enabled = 1 THEN 1 ELSE 0 END) as active_users
FROM users 
GROUP BY role;
```

### 6. Get Product Statistics
```sql
SELECT 
    category,
    COUNT(*) as product_count,
    AVG(price) as avg_price,
    SUM(stock_quantity) as total_stock
FROM products 
WHERE active = 1
GROUP BY category;
```

## 🔧 phpMyAdmin Features

### 1. **Browse Data**
- Click on any table to view all records
- Use search and filter options
- Export data to CSV, JSON, or other formats

### 2. **Structure**
- View table structure and indexes
- Modify columns and constraints
- Add or remove indexes

### 3. **SQL Tab**
- Execute custom SQL queries
- View query results in a table format
- Export query results

### 4. **Operations**
- Copy tables or databases
- Rename tables
- Truncate tables (clear all data)

## 🔐 Security Notes

### Default User Credentials
All sample users have the password: `password123`

| Username | Role | Email |
|----------|------|-------|
| admin | ADMIN | admin@example.com |
| john_doe | USER | john.doe@example.com |
| jane_smith | USER | jane.smith@example.com |
| bob_wilson | USER | bob.wilson@example.com |

### Security Recommendations
1. **Change default passwords** in production
2. **Use strong passwords** for MySQL root user
3. **Limit phpMyAdmin access** to trusted IPs
4. **Regular backups** using phpMyAdmin export feature

## 📈 Sample Data Included

### Users (4 records)
- 1 Admin user
- 3 Regular users

### Products (10 records)
- **Electronics**: iPhone, MacBook, Samsung Galaxy, Sony Headphones, Apple Watch, Canon Camera, Wireless Charger
- **Sports**: Nike Shoes, Adidas Shoes, Yoga Mat

## 🛠️ Troubleshooting

### Common Issues

1. **phpMyAdmin not accessible**
   - Check if Apache and MySQL are running
   - Verify port 80 is not blocked
   - Check firewall settings

2. **Import fails**
   - Ensure file size is within limits
   - Check SQL syntax in the file
   - Verify database exists

3. **Connection refused**
   - Start MySQL service
   - Check MySQL port (default: 3306)
   - Verify MySQL credentials

### Useful Commands
```bash
# Check if MySQL is running
netstat -an | findstr 3306

# Check Apache status
netstat -an | findstr 80

# Restart XAMPP services
# Use XAMPP Control Panel
```

## 📞 Support

If you encounter issues:
1. Check the XAMPP/WAMP/MAMP error logs
2. Verify all services are running
3. Check the application logs in your Spring Boot app
4. Ensure database connection settings match in `application.properties` 