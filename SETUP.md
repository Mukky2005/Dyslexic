# BrightBud - Complete Setup & Deployment Guide

## 📋 Table of Contents
1. [System Requirements](#system-requirements)
2. [Local Development Setup](#local-development-setup)
3. [Database Setup](#database-setup)
4. [Running the Application](#running-the-application)
5. [Testing the Features](#testing-the-features)
6. [Production Deployment](#production-deployment)
7. [Troubleshooting](#troubleshooting)

---

## 🖥️ System Requirements

### Required Software
- **Node.js** 16.x or higher ([Download](https://nodejs.org/))
- **Docker Desktop** ([Download](https://www.docker.com/products/docker-desktop/))
- **Git** (optional, for version control)
- **Modern Web Browser** (Chrome, Firefox, Safari, or Edge)

### Optional (for AI features)
- **Python** 3.9+ (for AI service)
- **Ollama** (for local LLM)

---

## 🚀 Local Development Setup

### Step 1: Verify Prerequisites

```bash
# Check Node.js version
node --version
# Should show v16.x.x or higher

# Check npm version
npm --version
# Should show 8.x.x or higher

# Check Docker
docker --version
# Should show Docker version 20.x.x or higher
```

### Step 2: Navigate to Project

```bash
cd c:\Users\mkmuk\OneDrive\Desktop\Dyslexic
```

### Step 3: Install Dependencies

✅ **Already completed!** (221 packages installed)

If you need to reinstall:
```bash
npm install
```

### Step 4: Create Environment File

```bash
# Windows Command Prompt
copy .env.example .env

# Windows PowerShell
Copy-Item .env.example .env
```

The default `.env.example` values are pre-configured for local development. No changes needed!

---

## 🗄️ Database Setup

### Start Database Services

```bash
docker-compose up -d
```

This command will:
- ✅ Pull PostgreSQL 15 Alpine image
- ✅ Pull Redis 7 Alpine image
- ✅ Create persistent volumes
- ✅ Initialize database with schema
- ✅ Start both services in background

### Verify Database is Running

```bash
docker ps
```

You should see:
```
CONTAINER ID   IMAGE                PORTS                    NAMES
xxxxx          postgres:15-alpine   0.0.0.0:5432->5432/tcp   BrightBud-postgres
xxxxx          redis:7-alpine       0.0.0.0:6379->6379/tcp   BrightBud-redis
```

### Check Database Logs (if needed)

```bash
docker logs BrightBud-postgres
```

---

## ▶️ Running the Application

### Start the Server

```bash
npm start
```

### Expected Output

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
║  API Documentation: http://localhost:3000/api/health      ║
║                                                           ║
╚═══════════════════════════════════════════════════════════╝
```

### Access the Application

Open your browser and navigate to:
```
http://localhost:3000
```

---

## 🧪 Testing the Features

### Test 1: Student Flow (Complete Journey)

1. **Landing Page**
   - Click "Student" role card
   - ✅ Verify consent modal appears

2. **Consent & Onboarding**
   - Check "I understand" checkbox
   - Click "Continue to Portal"
   - ✅ Verify redirect to onboarding

3. **Student Onboarding**
   - Enter name (optional): "Test Student"
   - Select age range: "10-12"
   - Select language: "English"
   - Select comfort modes: All three
   - Click "Continue to Assessment"
   - ✅ Verify redirect to screening

4. **Screening Assessment** (10-15 minutes)
   
   **Section A: Letter Recognition**
   - Answer 5 letter pair questions
   - ✅ Verify progress bar updates
   
   **Section B: Phonological Awareness**
   - Complete sound matching
   - Read non-words aloud
   - ✅ Verify audio playback works
   
   **Section C: Reading & Decoding**
   - Read passage
   - ✅ Verify timer counts
   
   **Section D: Writing & Spelling**
   - Complete dictation
   - Copy sentence
   - ✅ Verify input fields work
   
   **Section E: Memory & Sequencing**
   - Recall sequences
   - Follow instructions
   - ✅ Verify sequence disappears after 5s

5. **Results Page**
   - ✅ Verify celebration message
   - ✅ Verify support level displayed
   - ✅ Verify indicators show percentages
   - ✅ Verify recommendations appear
   - Click "Start My Learning Journey"

6. **Student Dashboard**
   - ✅ Verify personalized greeting
   - ✅ Verify learning mode badge
   - ✅ Verify progress ring
   - ✅ Verify activity cards
   - Click any activity

7. **Learning Session**
   - ✅ Verify lesson loads
   - ✅ Test audio button (TTS)
   - ✅ Test visual button
   - ✅ Test repeat button
   - ✅ Test hint button
   - Complete a lesson
   - ✅ Verify feedback appears

### Test 2: Teacher Flow

1. **Landing Page**
   - Click "Teacher" role card
   - Accept consent

2. **Teacher Dashboard**
   - ✅ Verify statistics cards (24 students, etc.)
   - ✅ Verify student list appears
   - Click on "Amara Silva"

3. **Student Detail Modal**
   - ✅ Verify learning indicators
   - ✅ Verify AI recommendations
   - ✅ Verify strengths & needs support
   - ✅ Verify teacher override section
   - Click "Generate Report"

### Test 3: Parent Flow

1. **Landing Page**
   - Click "Parent" role card
   - Accept consent

2. **Parent Dashboard**
   - ✅ Verify weekly summary metrics
   - ✅ Verify "How to Help at Home" section
   - ✅ Verify activity timeline
   - ✅ Verify teacher's notes
   - Click "Download PDF"

### Test 4: API Endpoints

```bash
# Health check
curl http://localhost:3000/api/health

# Should return:
# {"status":"healthy","timestamp":"...","version":"1.0.0"}
```

---

## 🌐 Production Deployment

### Option 1: Traditional Server

1. **Prepare Server**
   - Ubuntu 20.04+ or similar
   - Install Node.js, PostgreSQL, Redis
   - Configure firewall (ports 80, 443)

2. **Environment Configuration**
   ```bash
   # Update .env for production
   NODE_ENV=production
   PORT=3000
   DB_HOST=your-db-host
   DB_PASSWORD=strong-password
   JWT_SECRET=random-secure-string
   ```

3. **Install Dependencies**
   ```bash
   npm install --production
   ```

4. **Start with PM2**
   ```bash
   npm install -g pm2
   pm2 start backend/server.js --name BrightBud-learn
   pm2 save
   pm2 startup
   ```

5. **Configure Nginx**
   ```nginx
   server {
       listen 80;
       server_name your-domain.com;
       
       location / {
           proxy_pass http://localhost:3000;
           proxy_http_version 1.1;
           proxy_set_header Upgrade $http_upgrade;
           proxy_set_header Connection 'upgrade';
           proxy_set_header Host $host;
           proxy_cache_bypass $http_upgrade;
       }
   }
   ```

### Option 2: Docker Deployment

1. **Create Dockerfile**
   ```dockerfile
   FROM node:18-alpine
   WORKDIR /app
   COPY package*.json ./
   RUN npm install --production
   COPY . .
   EXPOSE 3000
   CMD ["npm", "start"]
   ```

2. **Build and Run**
   ```bash
   docker build -t BrightBud-learn .
   docker run -p 3000:3000 --env-file .env BrightBud-learn
   ```

### Option 3: Cloud Platforms

**Heroku:**
```bash
heroku create BrightBud-learn
heroku addons:create heroku-postgresql
heroku addons:create heroku-redis
git push heroku main
```

**Vercel/Netlify:**
- Deploy frontend as static site
- Deploy backend as serverless functions

**AWS/Azure/GCP:**
- Use managed PostgreSQL (RDS/Azure Database/Cloud SQL)
- Use managed Redis (ElastiCache/Azure Cache/Memorystore)
- Deploy on EC2/App Service/Compute Engine

---

## 🔧 Troubleshooting

### Issue: Port 3000 already in use

**Solution:**
```bash
# Find process using port 3000
netstat -ano | findstr :3000

# Kill the process (replace PID)
taskkill /PID <PID> /F

# Or change port in .env
PORT=3001
```

### Issue: Docker containers not starting

**Solution:**
```bash
# Stop all containers
docker-compose down

# Remove volumes
docker-compose down -v

# Restart
docker-compose up -d

# Check logs
docker logs BrightBud-postgres
docker logs BrightBud-redis
```

### Issue: Database connection error

**Solution:**
1. Verify Docker is running: `docker ps`
2. Check database credentials in `.env`
3. Restart database: `docker-compose restart postgres`
4. Check logs: `docker logs BrightBud-postgres`

### Issue: npm install fails

**Solution:**
```bash
# Clear npm cache
npm cache clean --force

# Delete node_modules
rm -rf node_modules

# Reinstall
npm install
```

### Issue: Cannot access http://localhost:3000

**Solution:**
1. Verify server is running (check terminal)
2. Check firewall settings
3. Try `http://127.0.0.1:3000`
4. Clear browser cache
5. Try different browser

### Issue: Fonts not loading

**Solution:**
1. Check internet connection (fonts load from Google Fonts)
2. Clear browser cache
3. Check browser console for errors

---

## 📊 Performance Optimization

### Database Indexing
Already configured in `schema.sql`:
- User email index
- Student ID indexes on all related tables
- Activity log timestamp index

### Caching Strategy
Redis is configured for:
- Session management
- Frequently accessed data
- API response caching

### Frontend Optimization
- Minify CSS/JS for production
- Enable gzip compression
- Use CDN for static assets
- Implement lazy loading

---

## 🔒 Security Checklist

- [x] JWT authentication implemented
- [x] Password hashing with bcrypt
- [x] SQL injection prevention (parameterized queries)
- [x] CORS configuration
- [ ] Rate limiting (add in production)
- [ ] HTTPS/SSL certificates (add in production)
- [ ] Input validation (enhance as needed)
- [ ] XSS protection (add CSP headers)

---

## 📈 Monitoring & Logging

### Application Logs
```bash
# View server logs
npm start

# With PM2
pm2 logs BrightBud-learn
```

### Database Monitoring
```bash
# PostgreSQL stats
docker exec -it BrightBud-postgres psql -U BrightBud_admin -d BrightBud_learn -c "SELECT * FROM pg_stat_activity;"

# Redis stats
docker exec -it BrightBud-redis redis-cli INFO
```

---

## 🎯 Next Steps

1. **Test thoroughly** - Go through all user flows
2. **Customize branding** - Update colors, logos, text
3. **Add content** - Create actual learning materials
4. **Integrate AI** - Connect Hugging Face and Ollama models
5. **Deploy** - Choose deployment platform and go live
6. **Monitor** - Set up analytics and error tracking
7. **Iterate** - Gather feedback and improve

---

## 📞 Support Resources

- **Documentation**: README.md, QUICKSTART.md
- **Walkthrough**: .gemini/antigravity/brain/.../walkthrough.md
- **API Reference**: Check backend/routes/ files
- **Database Schema**: backend/database/schema.sql

---

**🎉 Congratulations! Your BrightBud platform is ready to help students succeed!**

