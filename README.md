# BrightBud - AI-Powered Dyslexia Support System

![BrightBud](https://img.shields.io/badge/Version-1.0.0-blue)
![License](https://img.shields.io/badge/License-MIT-green)

**BrightBud** is an AI-powered, multilingual educational platform that provides early dyslexia screening, adaptive learning, and collaborative support for students, teachers, and parents.

## 🌟 Features

### For Students
- ✅ **Early Dyslexia Screening** - Comprehensive 5-section assessment (10-15 minutes)
- 🎯 **Adaptive Learning** - Personalized lessons that adapt to learning style
- 🎧 **Multi-Sensory Support** - Audio, visual, and text-based learning modes
- 📊 **Progress Tracking** - Visual progress indicators and achievement tracking
- 🌍 **Multilingual** - Support for English and Tamil (தமிழ்)

### For Teachers
- 👥 **Student Management** - Monitor multiple students from one dashboard
- 🤖 **AI Recommendations** - Data-driven teaching suggestions
- 📝 **Manual Override** - Customize learning plans as needed
- 📈 **Detailed Analytics** - Track student progress and identify patterns
- 📄 **Report Generation** - Automated progress reports

### For Parents
- 📱 **Weekly Summaries** - Easy-to-understand progress updates
- 🏠 **Home Support Guide** - Personalized suggestions for helping at home
- 💬 **Teacher Communication** - Direct messaging and meeting scheduling
- 📊 **Activity Timeline** - See what your child is learning

## 🏗️ Architecture

### Frontend
- **HTML5/CSS3/JavaScript** - Modern, responsive web application
- **Dyslexia-Friendly Design** - OpenDyslexic/Lexend fonts, high contrast, proper spacing
- **Accessibility First** - WCAG AA compliant, keyboard navigation, screen reader support

### Backend
- **Node.js + Express** - RESTful API server
- **PostgreSQL** - Relational database for user data and progress tracking
- **Redis** - Session management and caching
- **JWT Authentication** - Secure token-based authentication

### AI Integration (Future)
- **Hugging Face** - Sinhala dyslexic text correction model
- **Ollama** - Local LLM for text simplification and TTS
- **Adaptive Learning Engine** - Rule-based personalization system

## 🚀 Quick Start

### Prerequisites
- Node.js 16+ and npm
- Docker and Docker Compose (for database)
- Git

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/yourusername/BrightBud-learn.git
   cd BrightBud-learn
   ```

2. **Install dependencies**
   ```bash
   npm install
   ```

3. **Set up environment variables**
   ```bash
   cp .env.example .env
   # Edit .env with your configuration
   ```

4. **Start database services**
   ```bash
   docker-compose up -d
   ```

5. **Start the server**
   ```bash
   npm start
   ```

6. **Open your browser**
   ```
   http://localhost:3000
   ```

## 📁 Project Structure

```
BrightBud-learn/
├── backend/
│   ├── config/
│   │   └── database.js          # Database connection
│   ├── database/
│   │   └── schema.sql            # PostgreSQL schema
│   ├── routes/
│   │   ├── auth.js               # Authentication routes
│   │   ├── screening.js          # Screening assessment API
│   │   ├── learning.js           # Learning session API
│   │   ├── progress.js           # Progress tracking API
│   │   ├── reports.js            # Report generation API
│   │   └── users.js              # User management API
│   └── server.js                 # Main Express server
├── index.html                    # Landing page
├── student-onboarding.html       # Student onboarding
├── screening.html                # Dyslexia screening interface
├── screening-results.html        # Assessment results
├── student-dashboard.html        # Student dashboard
├── learning-session.html         # Learning interface
├── teacher-dashboard.html        # Teacher dashboard
├── parent-dashboard.html         # Parent dashboard
├── styles.css                    # Global styles
├── screening.js                  # Screening logic
├── docker-compose.yml            # Docker configuration
├── package.json                  # Node.js dependencies
└── README.md                     # This file
```

## 🎯 Usage Guide

### Student Flow
1. **Select Role** - Choose "Student" on landing page
2. **Accept Consent** - Understand the tool's purpose
3. **Onboarding** - Provide basic information (optional)
4. **Screening** - Complete 5-section assessment (10-15 min)
5. **View Results** - See personalized learning recommendations
6. **Start Learning** - Access adaptive lessons and activities

### Teacher Flow
1. **Select Role** - Choose "Teacher" on landing page
2. **View Dashboard** - See all students at a glance
3. **Student Details** - Click any student for detailed view
4. **AI Recommendations** - Review AI-generated suggestions
5. **Customize Plans** - Override AI recommendations as needed
6. **Generate Reports** - Create progress reports for parents

### Parent Flow
1. **Select Role** - Choose "Parent" on landing page
2. **Weekly Summary** - View child's progress
3. **Home Support** - Get personalized suggestions
4. **Activity Timeline** - See recent learning activities
5. **Contact Teacher** - Message or schedule meetings

## 🔧 API Endpoints

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login
- `GET /api/auth/verify` - Verify JWT token

### Screening
- `POST /api/screening/submit` - Submit assessment
- `GET /api/screening/results/:studentId` - Get results
- `GET /api/screening/history/:studentId` - Get assessment history

### Learning
- `POST /api/learning/session/start` - Start session
- `POST /api/learning/session/end` - End session
- `POST /api/learning/error/track` - Track errors

### Progress
- `GET /api/progress/:studentId` - Get progress data
- `GET /api/progress/activity/:studentId` - Get activity timeline

### Reports
- `POST /api/reports/generate` - Generate report
- `GET /api/reports/:studentId` - Get reports

## 🗄️ Database Schema

### Key Tables
- **users** - All users (students, teachers, parents)
- **screening_assessments** - Assessment results and indicators
- **learning_sessions** - Learning session data
- **error_tracking** - Student errors for adaptive learning
- **progress_reports** - Generated progress reports
- **activity_log** - User activity timeline

See `backend/database/schema.sql` for complete schema.

## 🎨 Design Principles

### Accessibility
- ✅ Dyslexia-friendly fonts (OpenDyslexic, Lexend)
- ✅ Minimum 16px font size, 1.6× line spacing
- ✅ High contrast colors (WCAG AA)
- ✅ No justified text, left-aligned only
- ✅ Keyboard navigation support
- ✅ Screen reader compatible

### UI Rules
- ❌ No ads or distractions
- ❌ No competitive scoring or leaderboards
- ❌ No medical terminology
- ✅ Encouraging, supportive language
- ✅ One primary task per screen
- ✅ Support tools always visible

## 🤝 Contributing

We welcome contributions! Please follow these steps:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🙏 Acknowledgments

- **OpenDyslexic Font** - Christian Boer
- **Hugging Face** - AI model hosting
- **Ollama** - Local LLM infrastructure
- Research on dyslexia screening and adaptive learning

## 📞 Support

For questions or support:
- Email: support@BrightBudlearn.com
- Documentation: [docs.BrightBudlearn.com](https://docs.BrightBudlearn.com)
- Issues: [GitHub Issues](https://github.com/yourusername/BrightBud-learn/issues)

## 🔮 Future Enhancements

- [ ] Mobile apps (iOS/Android)
- [ ] Offline-first functionality
- [ ] Handwriting analysis
- [ ] Emotion detection
- [ ] School LMS integration
- [ ] Government/NGO partnerships
- [ ] More language support

---

**Made with ❤️ for learners everywhere**

"# Srm-HAckS" 
