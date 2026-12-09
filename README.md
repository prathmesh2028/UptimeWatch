<p align="center">
  <picture>
    <source
      media="(prefers-color-scheme: dark)"
      srcset="docs/assets/uptimewatch-logo-dark.svg"
    />
    <source
      media="(prefers-color-scheme: light)"
      srcset="docs/assets/uptimewatch-logo-light.svg"
    />
    <img
      src="docs/assets/uptimewatch-logo-light.svg"
      alt="UptimeWatch"
      width="220"
    />
  </picture>
</p>

<p align="center">
  <a href="https://react.dev/"><img src="https://img.shields.io/badge/React-18.3.1-61DAFB?logo=react&logoColor=black" alt="React" /></a>
  <a href="https://spring.io/projects/spring-boot"><img src="https://img.shields.io/badge/Spring%20Boot-3.3.5-6DB33F?logo=springboot&logoColor=white" alt="Spring Boot" /></a>
  <a href="https://supabase.com/"><img src="https://img.shields.io/badge/Supabase-PostgreSQL-3ECF8E?logo=supabase&logoColor=white" alt="Supabase" /></a>
  <a href="https://redis.io/"><img src="https://img.shields.io/badge/Redis-DC382D?logo=redis&logoColor=white" alt="Redis" /></a>
  <a href="https://vercel.com/"><img src="https://img.shields.io/badge/Vercel-000000?logo=vercel&logoColor=white" alt="Vercel" /></a>
  <a href="https://render.com/"><img src="https://img.shields.io/badge/Render-46E3B7?logo=render&logoColor=black" alt="Render" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-yellow.svg" alt="License: MIT" /></a>
</p>

# UptimeWatch

**Never Miss a Moment of Downtime.**

A full-stack website uptime monitoring platform that continuously checks websites, measures response times, detects downtime and tracks availability through a centralized dashboard.

---

## About UptimeWatch

Website downtime causes lost revenue, brand damage and poor user experience. UptimeWatch automatically detects downtime, records incidents, and provides visibility into uptime statistics with real-time dashboards and historical monitoring data.

---

## Key Features

| Authentication | Monitoring | Dashboard |
|----------------|------------|-----------|
| 🔐 JWT Authentication | ⏱️ HTTP Health Checks | 📊 Real-time Statistics |
| 🔑 Redis Session Management | 📡 Response Time Tracking | 📈 Uptime Calculation |
| 🍪 HttpOnly Cookie Security | ⚠️ Downtime Detection | 📝 Incident History |
| 🛡️ CSRF Protection | 🔄 Automatic Recovery | ⏸️ Pause/Resume Monitors |
| 🚫 SSRF Protection | 🔒 Private IP Blocking | 🎯 User-Specific Data |

---

## Dashboard Preview

<p align="center">
  <img
    src="docs/assets/uptimewatch-dashboard.png"
    alt="UptimeWatch monitoring dashboard"
    width="100%"
  />
</p>

---

## System Architecture

```mermaid
graph TB
    Browser[Browser] --> React[React + Tailwind]
    React -->|Axios / REST| SpringBoot[Spring Boot API]
    SpringBoot --> SpringSecurity[Spring Security + JWT]
    SpringBoot --> RedisSession[Redis Session Store]
    SpringBoot -->|JPA / Hibernate| Supabase[(Supabase PostgreSQL)]
    Scheduler[Monitoring Worker] --> HTTP[HTTP Health Checker]
    HTTP --> Web[Websites]
    HTTP -->|Results| Supabase
    React --> Vercel[Vercel]
    SpringBoot --> Render[Render]
    Scheduler --> Render
```

---

## Technology Stack

**Frontend**: React 18, Tailwind CSS, Vite, React Router, Axios, Lucide Icons

**Backend**: Java 23, Spring Boot 3.3, Spring Security, Spring Data JPA, Maven

**Database & Infrastructure**: PostgreSQL, Supabase, Redis, JWT, Docker, Render, Vercel

---

## How It Works

**Authentication**: Register/Login → BCrypt verify → JWT generate → Redis session → HttpOnly cookie → Spring Security protect

**Monitoring**: Add monitor → Supabase store → Worker polls (5s) → HTTP check → Measure response → Persist result → Update state → Detect incident → Dashboard refresh

---

## Database Overview

**Supabase PostgreSQL**: Users, monitors, check history, incidents, activity events

**Redis**: JWT sessions, expiration, revocation

[Database & Data Model Documentation](docs/DATABASE_AND_DATA_MODEL.md)

---

## Project Structure

```
UptimeWatch/
├── backend/          # Spring Boot application
├── src/
│   ├── components/  # React components
│   ├── pages/        # Page components
│   ├── context/      # React context providers
│   ├── services/     # API services
│   ├── hooks/        # Custom React hooks
│   └── utils/        # Utility functions
├── docs/             # Developer Handbook
├── docker-compose.yml
├── package.json
└── README.md
```

---

## Quick Start

**Prerequisites**: Java 23+, Maven, Node.js, npm, Docker, Redis, Supabase account

```powershell
# Start Redis
docker compose up -d

# Configure backend/.env with Supabase and JWT secret

# Start backend
cd backend
mvn spring-boot:run

# Start frontend
npm install
npm run dev
```

Access at http://localhost:5173

[Development, Deployment & Testing Guide](docs/DEVELOPMENT_DEPLOYMENT_AND_TESTING.md)

---

## Documentation

- [Project Overview](docs/PROJECT_OVERVIEW.md)
- [Architecture](docs/ARCHITECTURE.md)
- [JWT Authentication](docs/JWT.md)
- [Database & Data Model](docs/DATABASE_AND_DATA_MODEL.md)
- [Monitoring Engine](docs/MONITORING_ENGINE.md)
- [Technology Stack](docs/TECHNOLOGY_STACK.md)
- [Development, Deployment & Testing](docs/DEVELOPMENT_DEPLOYMENT_AND_TESTING.md)
- [Codebase Map](docs/CODEBASE_MAP.md)
- [Documentation Index](docs/README.md)

---

## Project Status

**Implemented**: JWT auth, Redis sessions, monitor management, HTTP health checks, response time tracking, uptime calculation, downtime detection, incidents, automatic recovery, SSRF protection, real-time dashboard

**Future**: Email notifications, advanced analytics, historical reports, public status pages, additional alerting integrations

---

## License

MIT License - see [LICENSE](LICENSE)

---

Built with Java, React and a passion for reliable software.
