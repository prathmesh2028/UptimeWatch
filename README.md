# UptimeWatch

A modern website monitoring application built with React, Spring Boot, Supabase, and Redis.

## 🚀 Features

### Core Monitoring
- **Genuine HTTP Health Checks** - Real-time website monitoring with actual HTTP requests
- **Response Time Tracking** - Measure and display actual response times in milliseconds
- **Incident Management** - Automatic incident creation and resolution with downtime tracking
- **State Machine** - Deterministic state transitions (PENDING → UP/DOWN → PAUSED)
- **Check History** - Complete history of all health checks with pagination
- **Uptime Statistics** - 30-day check-based availability percentage calculation
- **SSRF Protection** - Comprehensive security against Server-Side Request Forgery attacks
- **DNS Rebinding Prevention** - Validates DNS resolution to prevent rebinding attacks
- **Multi-Instance Safe** - PostgreSQL row locking with SKIP LOCKED for concurrent workers
- **Background Worker** - Independent monitoring worker that runs without browser interaction

### User Features
- User authentication with JWT
- Activity tracking and logging
- Responsive dashboard
- Secure session management with Redis
- PostgreSQL database via Supabase
- Monitor pause/resume functionality
- Manual check-now trigger

## 🛠️ Tech Stack

### Frontend
- React 18
- Vite
- Tailwind CSS
- Lucide Icons

### Backend
- Java 23
- Spring Boot 3.3
- Spring Security
- Spring Data JPA
- Spring Data Redis
- Flyway (Database Migrations)
- PostgreSQL (Supabase)
- Redis (Session Management)

### Monitoring Engine
- Background Worker with Scheduled Polling
- PostgreSQL Row Locking (SKIP LOCKED)
- Bounded Thread Pool (10 parallel checks)
- HTTP Client with SSRF Protection
- DNS Resolution Validation
- IPv4/IPv6 Address Validation
- Cloud Metadata Endpoint Blocking

### Infrastructure
- Supabase (Database)
- Redis (Sessions)
- Vercel (Frontend hosting)
- Render (Backend hosting)

## 📋 Prerequisites

- Node.js 18+
- Java 23+
- Maven
- Docker & Docker Compose
- Git

## 🏃 Quick Start

### 1. Clone the Repository
```bash
git clone https://github.com/yourusername/uptimewatch.git
cd uptimewatch
```

### 2. Set Up Environment Variables

#### Frontend
```bash
cp .env.example .env
# Edit .env with your local API URL
```

#### Backend
```bash
cd backend
cp .env.example .env
# Edit .env with your Supabase and Redis credentials
```

### 3. Start Redis (Docker)
```bash
docker-compose up -d
```

### 4. Start Backend
```bash
cd backend
./start-backend.sh  # Linux/Mac
# or
.\start-backend.ps1  # Windows
```

### 5. Start Frontend
```bash
npm install
npm run dev
```

### 6. Access the Application
- Frontend: http://localhost:5173
- Backend: http://localhost:8080

## 📦 Deployment

See [DEPLOYMENT_GUIDE.md](./DEPLOYMENT_GUIDE.md) for detailed production deployment instructions.

### Quick Deployment Summary

1. **Backend API to Render**
   - Create Render Web Service using `backend/render.yaml`
   - Set environment variables in Render dashboard
   - Set `MONITORING_WORKER_ENABLED=false` for API service
   - Deploy from GitHub

2. **Monitoring Worker to Render**
   - Create Render Background Worker using `backend/render-worker.yaml`
   - Set `MONITORING_WORKER_ENABLED=true` for worker mode
   - Worker and API connect to the same Supabase and Redis

3. **Redis to Render**
   - Create Redis instance on Render
   - Copy Redis URL to backend environment variables

4. **Frontend to Vercel**
   - Connect GitHub repository to Vercel
   - Set `VITE_API_BASE_URL` environment variable
   - Deploy using `vercel.json` configuration

## 🔐 Security

- Environment variables are never committed to Git
- JWT secrets are stored in local `.env` files
- Database uses Supabase connection pooling
- Sessions managed securely with Redis
- CORS configured for specific origins
- **SSRF Protection** - Comprehensive URL validation blocking private IPs, localhost, and cloud metadata
- **DNS Rebinding Prevention** - Validates DNS resolution before HTTP requests
- **Port Restrictions** - Only HTTP (80) and HTTPS (443) ports allowed
- **User Data Isolation** - All monitoring data scoped to authenticated user
- **JWT Session Allowlist** - Redis-backed active session management with revocation

## 📁 Project Structure

```
uptimewatch/
├── backend/                 # Spring Boot backend
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/       # Java source code
│   │   │   │   └── com/uptimewatch/
│   │   │   │       ├── controller/     # REST controllers
│   │   │   │       ├── dto/            # Data transfer objects
│   │   │   │       ├── entity/         # JPA entities
│   │   │   │       ├── monitoring/     # Monitoring engine
│   │   │   │       ├── repository/     # JPA repositories
│   │   │   │       ├── security/       # Security configuration
│   │   │   │       ├── service/        # Business logic
│   │   │   │       └── UptimeWatchApplication.java
│   │   │   └── resources/
│   │   │       ├── application.yml    # Spring configuration
│   │   │       └── db/migration/      # Flyway migrations
│   │   └── test/           # Test files
│   ├── .env.example        # Environment variables template
│   └── pom.xml             # Maven configuration
├── src/                    # React frontend
│   ├── components/         # React components
│   ├── pages/              # Page components
│   ├── services/           # API services
│   ├── hooks/              # Custom React hooks
│   ├── context/            # React context providers
│   └── utils/              # Utility functions
├── docs/                   # Documentation
│   ├── phase-4.md          # Phase 4 documentation
│   └── phase-5.md          # Phase 5 monitoring engine
├── docker-compose.yml      # Redis Docker configuration
├── .env.example           # Frontend environment template
├── backend/
│   ├── .env.example       # Backend environment template
│   ├── render.yaml        # Render API service configuration
│   └── render-worker.yaml # Render worker configuration
├── DEPLOYMENT_GUIDE.md    # Production deployment guide
├── MONITORING_FIX_REPORT.md # Monitoring engine fix report
├── LOCAL_EXECUTION_INSTRUCTIONS.md # Local testing guide
└── README.md              # This file
```

## 🧪 Testing

### Backend Tests
```bash
cd backend
mvn test
```

### Frontend Tests
```bash
npm test
```

## 🔧 Monitoring Engine Architecture

The monitoring engine consists of several key components:

### Backend Components
- **MonitoringScheduler** - Background worker with 5-second polling interval
- **MonitorClaimService** - PostgreSQL row locking with SKIP LOCKED for multi-instance safety
- **MonitorExecutionService** - Executes health checks with bounded concurrency
- **MonitorResultPersistenceService** - Persists results and manages state transitions
- **IncidentService** - Manages incident lifecycle (creation, resolution)
- **HttpMonitoringClient** - HTTP client with redirect handling and timeout management
- **SafeUrlValidator** - SSRF protection with DNS rebinding prevention
- **MonitoringCleanupService** - Scheduled cleanup of old check records

### State Machine
- **PENDING** → **UP**: First successful check
- **PENDING/UP** → **DOWN**: 2 consecutive failures (creates incident)
- **DOWN** → **UP**: 2 consecutive successes (resolves incident)
- **PAUSED**: Manual pause, no checks performed

### Database Schema
- **monitors** - Extended with 17 monitoring fields (intervals, timeouts, status tracking, lease management)
- **monitor_checks** - Stores individual health check results with timestamps and response times
- **incidents** - Stores downtime incidents with duration tracking and status

See [docs/phase-5.md](./docs/phase-5.md) for complete implementation details.

## 📝 Environment Variables

### Frontend (.env)
```
VITE_API_BASE_URL=http://localhost:8080/api
```

### Backend (.env)
```
# Database & Authentication
SUPABASE_DB_URL=jdbc:postgresql://...
UPTIMEWATCH_JWT_SECRET=your-secret-here
REDIS_URL=redis://localhost:6379

# CORS & Cookies
APP_CORS_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:5173
APP_COOKIE_SECURE=false
APP_COOKIE_SAME_SITE=Lax

# Server
PORT=8080
SPRING_PROFILES_ACTIVE=default

# Monitoring Configuration
MONITORING_WORKER_ENABLED=true
MONITORING_CHECK_INTERVAL_DEFAULT=300
MONITORING_MIN_CHECK_INTERVAL=60
MONITORING_TIMEOUT_SECONDS=10
MONITORING_MAX_TIMEOUT_SECONDS=30
MONITORING_MAX_REDIRECTS=5
MONITORING_BATCH_SIZE=25
MONITORING_WORKER_CONCURRENCY=10
MONITORING_POLL_INTERVAL_MS=5000
MONITORING_CHECK_RETENTION_DAYS=30
```

See [ENVIRONMENT_VARIABLES.md](./ENVIRONMENT_VARIABLES.md) for complete configuration details.

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License.

## 🆘 Support

For issues and questions:
- Open an issue on GitHub
- Check the [DEPLOYMENT_GUIDE.md](./DEPLOYMENT_GUIDE.md)
- Review [LOCAL_EXECUTION_INSTRUCTIONS.md](./LOCAL_EXECUTION_INSTRUCTIONS.md) for local testing
- See [MONITORING_FIX_REPORT.md](./MONITORING_FIX_REPORT.md) for monitoring engine details
- See [docs/phase-5.md](./docs/phase-5.md) for monitoring engine implementation

## 🙏 Acknowledgments

- Supabase for the database hosting
- Render for backend hosting
- Vercel for frontend hosting
