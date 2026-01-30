# Spring Boot Backend - Build & Run Guide

## Quick Start

### 1. Build the Project

```bash
cd backend-java
mvn clean install
```

### 2. Run the Application

```bash
mvn spring-boot:run
```

Or run the JAR directly:
```bash
java -jar target/akura-learn-backend-1.0.0.jar
```

## Expected Output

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

## Verify Installation

### Check Health Endpoint
```bash
curl http://localhost:8080/api/auth/health
```

Expected response:
```json
{
  "status": "healthy",
  "timestamp": "2026-01-28T...",
  "version": "1.0.0"
}
```

### Access Swagger UI
Open browser: `http://localhost:8080/swagger-ui.html`

## Test API Endpoints

### Register User
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "password123",
    "role": "STUDENT",
    "name": "Test Student"
  }'
```

### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "password123"
  }'
```

## Common Issues

### Issue: Port 8080 in use
**Solution**: Change port in `application.yml`
```yaml
server:
  port: 8081
```

### Issue: Database connection error
**Solution**: Ensure PostgreSQL is running
```bash
docker-compose up -d
```

### Issue: Build errors
**Solution**: Clean and rebuild
```bash
mvn clean install -U
```

## Development Mode

For hot reload during development:
```bash
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Dspring.devtools.restart.enabled=true"
```

## Production Build

Create optimized JAR:
```bash
mvn clean package -DskipTests -Pproduction
```

Run in production:
```bash
java -jar target/akura-learn-backend-1.0.0.jar --spring.profiles.active=prod
```

---

**Status**: Backend ready to run! ✅
