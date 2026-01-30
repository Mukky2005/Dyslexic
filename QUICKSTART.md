# BrightBud - Quick Start Guide

## 🚀 Get Started in 5 Minutes

### Prerequisites
- Node.js 16+ installed
- Docker Desktop installed and running
- A web browser (Chrome, Firefox, Safari, or Edge)

---

## Step 1: Navigate to Project Directory

```bash
cd c:\Users\mkmuk\OneDrive\Desktop\Dyslexic
```

---

## Step 2: Install Dependencies

```bash
npm install
```

This will install all required Node.js packages including Express, PostgreSQL client, JWT, and more.

---

## Step 3: Start Database Services

```bash
docker-compose up -d
```

This starts:
- PostgreSQL database (port 5432)
- Redis cache (port 6379)

The database schema will be automatically initialized!

---

## Step 4: Create Environment File

```bash
copy .env.example .env
```

The default values in `.env.example` are already configured for local development. No changes needed!

---

## Step 5: Start the Server

```bash
npm start
```

You should see:
```
╔═══════════════════════════════════════════════════════════╗
║                                                           ║
║              🎓 BrightBud Server Started 🎓             ║
║                                                           ║
║  Server running on: http://localhost:3000                 ║
║  Environment: development                                 ║
║  Database: PostgreSQL (localhost:5432)                    ║
║  Cache: Redis (localhost:6379)                            ║
║                                                           ║
╚═══════════════════════════════════════════════════════════╝
```

---

## Step 6: Open Your Browser

Navigate to:
```
http://localhost:3000
```

---

## 🎯 Try It Out!

### As a Student:
1. Click "Student" role card
2. Accept the consent
3. Complete onboarding (select Tamil or English language)
4. Take the 10-15 minute screening assessment
5. View your personalized results
6. Explore your dashboard and start learning!

### As a Teacher:
1. Click "Teacher" role card
2. Accept the consent
3. View the sample student dashboard
4. Click on a student to see detailed analytics
5. Review AI recommendations
6. Generate reports

### As a Parent:
1. Click "Parent" role card
2. Accept the consent
3. View weekly progress summary
4. Read "How to Help at Home" suggestions
5. Check activity timeline
6. Review teacher's notes

---

## 🛑 Stopping the Application

### Stop the server:
Press `Ctrl+C` in the terminal

### Stop database services:
```bash
docker-compose down
```

---

## 🔧 Troubleshooting

### Port 3000 already in use?
Change the PORT in `.env` file:
```
PORT=3001
```

### Database connection error?
Make sure Docker is running:
```bash
docker ps
```

You should see `BrightBud-postgres` and `BrightBud-redis` containers.

### Can't see the database?
Restart Docker containers:
```bash
docker-compose down
docker-compose up -d
```

---

## 📚 Next Steps

- Read the full [README.md](README.md) for detailed documentation
- Check [walkthrough.md](.gemini/antigravity/brain/d22f8b59-4b56-486d-9938-2e6377af6722/walkthrough.md) for feature details
- Explore the API at `http://localhost:3000/api/health`

---

## 🎓 Sample Accounts

The database includes test accounts:

**Student:**
- Email: student@test.com
- Password: (set during registration)

**Teacher:**
- Email: teacher@test.com
- Password: (set during registration)

**Parent:**
- Email: parent@test.com
- Password: (set during registration)

---

**Happy Learning! 🚀**

