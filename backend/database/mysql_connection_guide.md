# MySQL Connection Guide for yamaDB

This guide will help you connect your Spring Boot application to the MySQL database named `yamaDB`.

## 🔧 Current Configuration

Your application is already configured to connect to `yamaDB`:

```properties
# MySQL Database Configuration - yamaDB
spring.datasource.url=jdbc:mysql://localhost:3306/yamaDB?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
spring.jpa.hibernate.ddl-auto=validate
```

## 🚀 Step-by-Step Connection Setup

### Step 1: Ensure MySQL is Running

#### Using XAMPP:
1. Open XAMPP Control Panel
2. Start **MySQL** service
3. Verify MySQL is running on port 3306

#### Using Command Line:
```bash
# Check if MySQL is running
netstat -an | findstr 3306

# Or check MySQL service status
sc query mysql
```

### Step 2: Create yamaDB Database

#### Option A: Using phpMyAdmin
1. Open: `http://localhost/phpmyadmin`
2. Click **"New"** in left sidebar
3. Enter database name: `yamaDB`
4. Select collation: `utf8mb4_unicode_ci`
5. Click **"Create"**

#### Option B: Using MySQL Command Line
```bash
mysql -u root -p
```

Then run:
```sql
CREATE DATABASE yamaDB CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### Step 3: Import Database Structure and Data

#### Using phpMyAdmin:
1. Select `yamaDB` from left sidebar
2. Click **"Import"** tab
3. Choose file: `database/yamaDB_setup.sql`
4. Click **"Go"**

#### Using MySQL Command Line:
```bash
mysql -u root -p yamaDB < database/yamaDB_setup.sql
```

### Step 4: Verify Database Setup

Run the verification script in phpMyAdmin:
1. Select `yamaDB` database
2. Click **"SQL"** tab
3. Copy and paste content from `database/connection_test.sql`
4. Click **"Go"**

Expected Results:
- ✅ yamaDB database exists
- ✅ 2 tables: `users` and `products`
- ✅ 4 users and 10 products
- ✅ All foreign key relationships valid

### Step 5: Test Spring Boot Connection

1. **Start your Spring Boot application:**
```bash
./mvnw spring-boot:run
```

2. **Check application logs** for connection success:
```
INFO  - HikariPool-1 - Starting...
INFO  - HikariPool-1 - Start completed.
INFO  - Hibernate ORM core version 6.6.22.Final
INFO  - Initialized JPA EntityManagerFactory
```

3. **Test API endpoints:**
```bash
# Test if server is running
curl http://localhost:8080

# Test authentication (if you have endpoints)
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"password123"}'
```

## 🔍 Troubleshooting

### Common Connection Issues

#### 1. **Connection Refused**
```
Error: Communications link failure
```
**Solution:**
- Ensure MySQL service is running
- Check if port 3306 is available
- Verify MySQL is listening on localhost

#### 2. **Access Denied**
```
Error: Access denied for user 'root'@'localhost'
```
**Solution:**
- Check MySQL root password
- Update `application.properties` with correct password
- Or reset MySQL root password

#### 3. **Database Not Found**
```
Error: Unknown database 'yamaDB'
```
**Solution:**
- Create yamaDB database first
- Import the setup SQL file
- Verify database name spelling

#### 4. **Table Not Found**
```
Error: Table 'yamaDB.users' doesn't exist
```
**Solution:**
- Import the complete `yamaDB_setup.sql` file
- Check if tables were created properly

### Verification Commands

#### Check MySQL Status:
```bash
# Windows
sc query mysql

# Check if port 3306 is listening
netstat -an | findstr 3306
```

#### Test MySQL Connection:
```bash
mysql -u root -p
```

#### Check Database:
```sql
SHOW DATABASES;
USE yamaDB;
SHOW TABLES;
SELECT COUNT(*) FROM users;
SELECT COUNT(*) FROM products;
```

## 📊 Expected Database State

After successful setup, you should have:

### Users Table (4 records)
| id | username | email | role | enabled |
|----|----------|-------|------|---------|
| 1 | admin | admin@example.com | ADMIN | 1 |
| 2 | john_doe | john.doe@example.com | USER | 1 |
| 3 | jane_smith | jane.smith@example.com | USER | 1 |
| 4 | bob_wilson | bob.wilson@example.com | USER | 1 |

### Products Table (10 records)
- Electronics: 7 products
- Sports: 3 products
- Total value: ~$6,000

## 🔐 Security Recommendations

1. **Change default MySQL password**
2. **Use environment variables for database credentials**
3. **Limit database access to application only**
4. **Regular backups**

## 📈 Next Steps

1. **Test API endpoints** with sample data
2. **Add new users and products** via API
3. **Monitor application logs** for any issues
4. **Set up regular database backups**

Your Spring Boot application should now be successfully connected to the `yamaDB` MySQL database! 