# E-commerce Backend API

A Spring Boot backend application for an e-commerce platform with JWT authentication and product management.

## Features

- **User Authentication**: Register and login with JWT tokens
- **Product Management**: Full CRUD operations for products
- **Role-based Access**: User and Admin roles with different permissions
- **Search and Filtering**: Search products by keyword, category, etc.
- **Pagination**: Paginated responses for product listings
- **Validation**: Input validation for all endpoints
- **Error Handling**: Comprehensive error handling with proper HTTP status codes

## Technology Stack

- **Spring Boot 3.5.4**
- **Spring Security** with JWT
- **Spring Data JPA**
- **H2 Database** (for development)
- **MySQL** (for production)
- **Maven**

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

### Running the Application

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd backend
   ```

2. **Build the project**
   ```bash
   mvn clean install
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

The application will start on `http://localhost:8080`

### Database

- **Development**: H2 in-memory database
- **H2 Console**: Available at `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:testdb`
  - Username: `sa`
  - Password: `password`

## API Endpoints

### Authentication

#### Register User
```
POST /api/auth/register
Content-Type: application/json

{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe"
}
```

#### Login
```
POST /api/auth/login
Content-Type: application/json

{
  "username": "john_doe",
  "password": "password123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "role": "USER"
}
```

### Products (Public Endpoints - No Authentication Required)

#### Get All Products (Paginated)
```
GET /api/products/public?page=0&size=10
```

#### Get Product by ID
```
GET /api/products/public/{id}
```

#### Get Products by Category
```
GET /api/products/public/category/{category}
```

#### Search Products
```
GET /api/products/public/search?keyword=phone&page=0&size=10
```

### Products (Protected Endpoints - Authentication Required)

**Note**: All protected endpoints require the `Authorization` header with the JWT token:
```
Authorization: Bearer <your-jwt-token>
```

#### Create Product
```
POST /api/products
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "iPhone 15",
  "description": "Latest iPhone model",
  "price": 999.99,
  "stockQuantity": 50,
  "category": "Electronics",
  "imageUrl": "https://example.com/iphone15.jpg"
}
```

#### Get All Products (Authenticated)
```
GET /api/products?page=0&size=10
Authorization: Bearer <token>
```

#### Get Product by ID (Authenticated)
```
GET /api/products/{id}
Authorization: Bearer <token>
```

#### Update Product
```
PUT /api/products/{id}
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "iPhone 15 Pro",
  "description": "Updated description",
  "price": 1099.99,
  "stockQuantity": 45,
  "category": "Electronics",
  "imageUrl": "https://example.com/iphone15pro.jpg"
}
```

#### Delete Product
```
DELETE /api/products/{id}
Authorization: Bearer <token>
```

#### Get Products by Category (Authenticated)
```
GET /api/products/category/{category}
Authorization: Bearer <token>
```

#### Search Products (Authenticated)
```
GET /api/products/search?keyword=phone&page=0&size=10
Authorization: Bearer <token>
```

#### Get Products by User
```
GET /api/products/user/{userId}
Authorization: Bearer <token>
```

## Data Models

### User
```json
{
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "role": "USER",
  "enabled": true
}
```

### Product
```json
{
  "id": 1,
  "name": "iPhone 15",
  "description": "Latest iPhone model",
  "price": 999.99,
  "stockQuantity": 50,
  "category": "Electronics",
  "imageUrl": "https://example.com/iphone15.jpg",
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00",
  "active": true,
  "createdBy": {
    "id": 1,
    "username": "john_doe"
  }
}
```

## Security

- **JWT Authentication**: Stateless authentication using JWT tokens
- **Password Encryption**: BCrypt password hashing
- **Role-based Authorization**: Different permissions for USER and ADMIN roles
- **CORS Configuration**: Configured for cross-origin requests
- **Input Validation**: Comprehensive validation for all inputs

## Error Handling

The API returns appropriate HTTP status codes and error messages:

- `200 OK`: Successful operation
- `201 Created`: Resource created successfully
- `400 Bad Request`: Invalid input or business logic error
- `401 Unauthorized`: Authentication required
- `403 Forbidden`: Insufficient permissions
- `404 Not Found`: Resource not found
- `500 Internal Server Error`: Unexpected server error

## Configuration

### Application Properties

Key configuration options in `application.properties`:

```properties
# Database
spring.datasource.url=jdbc:h2:mem:testdb
spring.jpa.hibernate.ddl-auto=create-drop

# JWT
jwt.secret=your-secret-key-here
jwt.expiration=86400000

# Server
server.port=8080
```

## Development

### Adding New Features

1. Create entity models in `com.yama.backend.model`
2. Create repositories in `com.yama.backend.repository`
3. Create services in `com.yama.backend.service`
4. Create controllers in `com.yama.backend.controller`
5. Add DTOs in `com.yama.backend.dto` if needed

### Testing

Run tests with:
```bash
mvn test
```

## Production Deployment

For production deployment:

1. **Database**: Configure MySQL or PostgreSQL
2. **JWT Secret**: Use a strong, unique secret key
3. **CORS**: Configure allowed origins properly
4. **Logging**: Configure appropriate logging levels
5. **Security**: Review and harden security configuration

## License

This project is licensed under the MIT License. 