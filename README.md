# UptimeWatch

**Never Miss a Moment of Downtime.**

<div align="center">

![heartbeat](heartbeat.png)

[![React](https://img.shields.io/badge/React-18.3.1-61DAFB?logo=react&logoColor=black)](https://react.dev/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Supabase](https://img.shields.io/badge/Supabase-PostgreSQL-3ECF8E?logo=supabase&logoColor=white)](https://supabase.com/)
[![Redis](https://img.shields.io/badge/Redis-DC382D?logo=redis&logoColor=white)](https://redis.io/)
[![Vercel](https://img.shields.io/badge/Vercel-000000?logo=vercel&logoColor=white)](https://vercel.com/)
[![Render](https://img.shields.io/badge/Render-46E3B7?logo=render&logoColor=black)](https://render.com/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

</div>

UptimeWatch is a full-stack website uptime monitoring platform that continuously checks registered websites, measures response times, detects downtime and tracks availability through a centralized dashboard.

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

![heartbeat](heartbeat.png)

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

### Frontend
[![React](https://img.shields.io/badge/React-18.3.1-61DAFB?logo=react&logoColor=black)](https://react.dev/)
[![Tailwind CSS](https://img.shields.io/badge/Tailwind-3.4.14-38B2AC?logo=tailwindcss&logoColor=white)](https://tailwindcss.com/)
[![Vite](https://img.shields.io/badge/Vite-5.4.10-646CFF?logo=vite&logoColor=white)](https://vitejs.dev/)
[![React Router](https://img.shields.io/badge/React%20Router-6.26.2-CA4245?logo=reactrouter&logoColor=white)](https://reactrouter.com/)
[![Axios](https://img.shields.io/badge/Axios-1.7.7-5A29E4?logo=axios&logoColor=white)](https://axios-http.com/)
[![Lucide](https://img.shields.io/badge/Lucide-0.451.0-8892BF?logo=lucide&logoColor=white)](https://lucide.dev/)

### Backend
[![Java](https://img.shields.io/badge/Java-23-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Spring Security](https://img.shields.io/badge/Spring%20Security-6DB33F?logo=springsecurity&logoColor=white)](https://spring.io/projects/spring-security)
[![Spring Data JPA](https://img.shields.io/badge/Spring%20Data%20JPA-6DB33F?logo=spring&logoColor=white)](https://spring.io/projects/spring-data-jpa)
[![Maven](https://img.shields.io/badge/Maven-C71A36?logo=apachemaven&logoColor=white)](https://maven.apache.org/)

### Database & Infrastructure
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Supabase](https://img.shields.io/badge/Supabase-3ECF8E?logo=supabase&logoColor=white)](https://supabase.com/)
[![Redis](https://img.shields.io/badge/Redis-DC382D?logo=redis&logoColor=white)](https://redis.io/)
[![JWT](https://img.shields.io/badge/JWT-0.12.6-FF0055?logo=jsonwebtokens&logoColor=white)](https://jwt.io/)
[![Docker](https://img.shields.io/badge/Docker-2496ED?logo=docker&logoColor=white)](https://www.docker.com/)
[![Render](https://img.shields.io/badge/Render-46E3B7?logo=render&logoColor=black)](https://render.com/)
[![Vercel](https://img.shields.io/badge/Vercel-000000?logo=vercel&logoColor=white)](https://vercel.com/)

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
