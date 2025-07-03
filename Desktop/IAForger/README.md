# IAForger - Spring Boot Application

## Overview
IAForger is a Spring Boot application with RESTful API for user management, featuring:
- User CRUD operations
- Product and Dataset management
- RabbitMQ messaging
- MySQL database integration
- Security configuration
- Docker support

## Prerequisites
- Java 17 or higher
- Maven 3.6+
- Docker and Docker Compose (optional)

## Getting Started

### 1. Clone the Repository
```bash
git clone <repository-url>
cd IAForger
```

### 2. Start Services with Docker Compose
```bash
docker-compose up -d
```
This will start:
- MySQL database on port 3306
- RabbitMQ on port 5672 (management UI on port 15672)

### 3. Run the Application
```bash
./mvnw spring-boot:run
```

Or on Windows:
```bash
mvnw.cmd spring-boot:run
```

### 4. Test the Application
The application will be available at `http://localhost:8080`

#### Health Check
```bash
curl http://localhost:8080/api/users/health
```

#### Create a User
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123",
    "role": "USER"
  }'
```

#### Get All Users
```bash
curl http://localhost:8080/api/users
```

## API Endpoints

### Users
- `GET /api/users` - Get all users
- `GET /api/users/{id}` - Get user by ID
- `GET /api/users/username/{username}` - Get user by username
- `POST /api/users` - Create a new user
- `PUT /api/users/{id}` - Update user
- `DELETE /api/users/{id}` - Delete user
- `GET /api/users/health` - Health check

## Configuration

### Database Configuration
- **URL**: `jdbc:mysql://localhost:3306/mydatabase`
- **Username**: `myuser`
- **Password**: `secret`

### RabbitMQ Configuration
- **Host**: `localhost`
- **Port**: `5672`
- **Username**: `guest`
- **Password**: `guest`
- **Management UI**: `http://localhost:15672`

## Development

### Run Tests
```bash
./mvnw test
```

### Build JAR
```bash
./mvnw clean package
```

### Run with Different Profile
```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

## Features

### Security
- BCrypt password encoding
- CORS enabled for all origins
- REST API authentication disabled (for development)

### Database
- JPA/Hibernate with MySQL
- Automatic table creation/update
- Entity validation

### Messaging
- RabbitMQ integration
- JSON message conversion
- Queue and exchange configuration

### Error Handling
- Global exception handler
- Validation error responses
- Custom exceptions

## Troubleshooting

1. **Database Connection Issues**
   - Ensure MySQL is running: `docker-compose ps`
   - Check connection properties in `application.properties`

2. **RabbitMQ Issues**
   - RabbitMQ is optional for basic functionality
   - Check RabbitMQ status: `docker-compose ps`

3. **Port Conflicts**
   - Change server port in `application.properties`: `server.port=8081`

## Project Structure
```
src/
├── main/
│   ├── java/com/iaforge/IAForger/
│   │   ├── config/          # Configuration classes
│   │   ├── controller/      # REST controllers
│   │   ├── DTO/            # Data Transfer Objects
│   │   ├── exception/      # Custom exceptions
│   │   ├── messaging/      # RabbitMQ configuration
│   │   ├── model/          # JPA entities
│   │   ├── repository/     # Data repositories
│   │   └── service/        # Business logic
│   └── resources/
│       └── application.properties
└── test/
    └── java/com/iaforge/IAForger/
        └── IaForgerApplicationTests.java
```
