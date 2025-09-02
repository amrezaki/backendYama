# Database Documentation (MySQL)

This directory contains SQL scripts for the Backend Application database using MySQL.

## Database Configuration

The application uses **MySQL database** with the following configuration:
- **Database Name**: `backend_db`
- **Host**: `localhost`
- **Port**: `3306` (default MySQL port)
- **Username**: `root` (or your MySQL username)
- **Password**: (your MySQL password)

## Files Description

### 1. `schema.sql`
Contains the database schema definition for MySQL:
- `users` table with authentication and user management
- `products` table with product catalog management
- Indexes for performance optimization
- Proper MySQL data types and constraints

### 2. `sample_data.sql`
Contains sample data to populate the database:
- 4 sample users (1 admin, 3 regular users) with BCrypt hashed passwords
- 10 sample products across different categories

### 3. `init.sql`
Complete initialization script that:
- Creates the database if it doesn't exist
- Drops existing tables
- Creates fresh schema
- Inserts sample data
- Shows confirmation counts

## Database Schema

### Users Table
```sql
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
```

### Products Table
```sql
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
```

## How to Set Up MySQL Database

### 1. Install MySQL
- Download and install MySQL Server from the official website
- Or use a package manager like `apt`, `yum`, or `brew`

### 2. Create Database and Tables
```bash
# Connect to MySQL
mysql -u root -p

# Run the initialization script
source database/init.sql
```

### 3. Update Application Properties
Update `src/main/resources/application.properties`:
```properties
# MySQL Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/backend_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=your_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
spring.jpa.hibernate.ddl-auto=validate
```

### 4. Add MySQL Dependency
Add to `pom.xml`:
```xml
<dependency>
    <groupId>mysql</groupId>
    <artifactId>mysql-connector-java</artifactId>
    <version>8.0.33</version>
</dependency>
```

## How to Access the Database

### 1. MySQL Command Line
```bash
mysql -u root -p backend_db
```

### 2. MySQL Workbench
- Connect to your MySQL server
- Select the `backend_db` database

### 3. Sample Queries

#### Get all users
```sql
SELECT * FROM users;
```

#### Get all products with creator information
```sql
SELECT p.*, u.username as created_by_username 
FROM products p 
JOIN users u ON p.created_by = u.id;
```

#### Get products by category
```sql
SELECT * FROM products WHERE category = 'Electronics';
```

#### Get low stock products (less than 20 items)
```sql
SELECT * FROM products WHERE stock_quantity < 20;
```

#### Get products created in the last 30 days
```sql
SELECT * FROM products 
WHERE created_at >= DATE_SUB(NOW(), INTERVAL 30 DAY);
```

## Notes

- **Passwords**: All sample users have the password `password123` (BCrypt hashed)
- **Backup**: Use `mysqldump` to backup your database
- **Performance**: Indexes are created for better query performance
- **Security**: Change default passwords in production
- **Migration**: Use Flyway or Liquibase for database migrations in production 