# UptimeWatch Developer Handbook

Complete technical documentation for your full-stack website monitoring application.

## What This Handbook Explains

- **Actual implementation** of UptimeWatch as it exists today
- **Why** each technology was selected and how components communicate
- **How** the project evolved through development milestones
- **What problems** were encountered and exactly how they were solved
- **Where** each feature is implemented in the source code

## Documentation Files

| File | Description |
|------|-------------|
| [PROJECT_OVERVIEW.md](./PROJECT_OVERVIEW.md) | Project introduction, features, development journey, problems, user journey |
| [ARCHITECTURE.md](./ARCHITECTURE.md) | System architecture diagrams, authentication flow, monitoring, deployment |
| [JWT.md](./JWT.md) | JWT authentication, Redis sessions, HttpOnly cookies, CORS/CSRF |
| [DATABASE_AND_DATA_MODEL.md](./DATABASE_AND_DATA_MODEL.md) | Supabase schema, entity relationships, data flows, security |
| [MONITORING_ENGINE.md](./MONITORING_ENGINE.md) | Monitoring worker, execution flow, state machine, uptime, incidents |
| [TECHNOLOGY_STACK.md](./TECHNOLOGY_STACK.md) | Technology glossary for all components |
| [DEVELOPMENT_DEPLOYMENT_AND_TESTING.md](./DEVELOPMENT_DEPLOYMENT_AND_TESTING.md) | Local setup, deployment, testing |
| [CODEBASE_MAP.md](./CODEBASE_MAP.md) | Source code navigation guide |

## Recommended Reading Order

**For beginners:**
1. PROJECT_OVERVIEW.md - What UptimeWatch is
2. TECHNOLOGY_STACK.md - Technologies used
3. ARCHITECTURE.md - How components connect
4. JWT.md - Authentication system
5. DATABASE_AND_DATA_MODEL.md - Data layer
6. MONITORING_ENGINE.md - Monitoring system
7. DEVELOPMENT_DEPLOYMENT_AND_TESTING.md - Run and deploy
8. CODEBASE_MAP.md - Navigate code

**For interviews:**
1. PROJECT_OVERVIEW.md - Project intro and journey
2. ARCHITECTURE.md - System architecture
3. JWT.md - Authentication explanation
4. MONITORING_ENGINE.md - Monitoring explanation
5. TECHNOLOGY_STACK.md - Quick reference

## Quick Reference

### Core Features
- JWT authentication with Redis sessions
- HTTP health checks with SSRF protection
- Response time tracking and uptime calculation
- Incident management with automatic recovery
- Multi-instance safe monitoring with SKIP LOCKED

### Tech Stack
- **Frontend**: React, Vite, Tailwind, Axios
- **Backend**: Java 23, Spring Boot, Spring Security, Spring Data JPA
- **Database**: Supabase PostgreSQL, Redis
- **Infrastructure**: Vercel (frontend), Render (backend & worker)

### Key Files
- Frontend: `src/pages/`, `src/services/`, `src/components/`
- Backend: `backend/src/main/java/com/uptimewatch/`
- Migrations: `backend/src/main/resources/db/migration/`

---

**Last Updated:** December 9, 2026
