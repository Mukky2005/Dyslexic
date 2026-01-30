# Spring Boot Backend - Setup Guide

## Prerequisites
- Java 21 (JDK 21)
- Maven 3.9+
- PostgreSQL 15
- Redis (optional, for caching)

## Installation

### 1. Install Java 21

**Windows:**
```bash
# Download from https://www.oracle.com/java/technologies/downloads/#java21
# Or use SDKMAN
sdk install java 21-open
```

**Verify:**
```bash
java -version
# Should show: openjdk version "21"
```

### 2. Navigate to Backend Directory

```bash
cd backend-java
```

### 3. Build the Project

```bash
mvn clean install
```

This will:
- Download all dependencies
- Compile Java code
- Run tests
- Create JAR file

### 4. Configure Environment

Create `.env` file or set environment variables:

```bash
DB_HOST=localhost
DB_PORT=5432
DB_NAME=akura_learn
DB_USER=akura_admin
DB_PASSWORD=akura_secure_pass_2024

REDIS_HOST=localhost
REDIS_PORT=6379

JWT_SECRET=your_super_secret_jwt_key_change_in_production
JWT_EXPIRES_IN=604800000

GOOGLE_CLIENT_ID=your_google_client_id
GOOGLE_CLIENT_SECRET=your_google_client_secret

AI_SERVICE_URL=http://localhost:5000
CORS_ORIGIN=http://localhost:3000
```

### 5. Start the Application

```bash
mvn spring-boot:run
```

Or run the JAR:
```bash
java -jar target/akura-learn-backend-1.0.0.jar
```

Expected output:
```
╔═══════════════════════════════════════════════════════════╗
║                                                           ║
║              🎓 Akura Learn Server Started 🎓             ║
║                                                           ║
║  Framework: Spring Boot 4.0.2                             ║
║  Java Version: 21 (LTS)                                   ║
║  Server: http://localhost:8080                            ║
║  API Docs: http://localhost:8080/swagger-ui.html          ║
║                                                           ║
╚═══════════════════════════════════════════════════════════╝
```

## API Documentation

Access Swagger UI:
```
http://localhost:8080/swagger-ui.html
```

## Testing

Run tests:
```bash
mvn test
```

## Production Build

Create optimized JAR:
```bash
mvn clean package -DskipTests
```

Run in production:
```bash
java -jar target/akura-learn-backend-1.0.0.jar --spring.profiles.active=prod
```

## Key Features

### Java 21 Features Used
- ✅ Records for DTOs
- ✅ Pattern matching
- ✅ Text blocks
- ✅ Virtual threads (in async operations)

### Spring Boot 4.0.2 Features
- ✅ Native compilation support
- ✅ Observability with Micrometer
- ✅ Problem Details (RFC 7807)
- ✅ Virtual threads support

## Endpoints

### Authentication
- `POST /api/auth/register` - Register user
- `POST /api/auth/login` - Login
- `GET /api/auth/health` - Health check

### Screening
- `POST /api/screening/submit` - Submit assessment
- `GET /api/screening/results/{studentId}` - Get results
- `GET /api/screening/history/{studentId}` - Get history

## Troubleshooting

### Port 8080 already in use
Change port in `application.yml`:
```yaml
server:
  port: 8081
```

### Database connection error
Verify PostgreSQL is running:
```bash
docker ps | grep postgres
```

### Build errors
Clean and rebuild:
```bash
mvn clean install -U
```

---

**Status**: Spring Boot backend ready! ✅
