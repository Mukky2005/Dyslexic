# BrightBud Testing Guide

## 1. Running the Application

### Backend (Server)
The backend is a Spring Boot application running on port `8080`.
**Command:**
```powershell
cd backend-java
mvn spring-boot:run
```
*Wait for the log message:* `Started BrightBudApplication in ...`

### Frontend (Client)
The frontend consists of static HTML files.
**Command:**
```powershell
# In the root directory (c:\Users\mkmuk\OneDrive\Desktop\Dyslexic)
start index.html
```

---

## 2. Sample Data for API Testing

### A. Register a New Student
**URL:** `POST http://localhost:8080/api/auth/register`
**Body:**
```json
{
    "name": "Arjun Kumar",
    "email": "arjun.test@example.com",
    "password": "Password@123",
    "role": "STUDENT"
}
```
**Response:** Save the `token` from the response for the next steps.

### B. Submit Screening Assessment
**URL:** `POST http://localhost:8080/api/screening/submit`
**Header:** `Authorization: Bearer <YOUR_TOKEN>`
**Body:**
```json
{
    "studentId": "<USER_ID_FROM_REGISTER_RESPONSE>",
    "riskLevel": "Moderate",
    "recommendedTrack": "Visual Tracing Support",
    "indicators": {
        "phonetic": 0.35,
        "visual": 0.65,
        "memory": 0.40,
        "fluency": 0.50
    },
    "responses": {
        "sectionA": [
            { "taskIndex": 0, "answer": "different", "responseTime": 1500 }
        ]
    }
}
```

### C. Start a Learning Session
**URL:** `POST http://localhost:8080/api/learning/session/start`
**Header:** `Authorization: Bearer <YOUR_TOKEN>`
**Body:**
```json
{
    "studentId": "<USER_ID_FROM_REGISTER_RESPONSE>",
    "moduleName": "Tamil Phonetics Intro"
}
```
**Response:** Save the `id` (Session ID).

### D. End a Learning Session
**URL:** `POST http://localhost:8080/api/learning/session/end`
**Header:** `Authorization: Bearer <YOUR_TOKEN>`
**Body:**
```json
{
    "sessionId": "<SESSION_ID_FROM_START_RESPONSE>",
    "status": "COMPLETED",
    "score": 90,
    "durationMinutes": 12
}
```

### E. Teacher: List Students
**URL:** `GET http://localhost:8080/api/users/students`
**Header:** `Authorization: Bearer <YOUR_TOKEN>` (Make sure to register/login as a user first)
