# UptimeWatch Project Overview

## What is UptimeWatch?

UptimeWatch is a full-stack website uptime monitoring application that continuously checks website availability, tracks response times, manages incidents, and provides real-time dashboards.

### Problem Solved

Website downtime causes lost revenue, brand damage, and poor user experience. UptimeWatch automatically detects downtime, records incidents, and provides visibility into uptime statistics.

### Main Functionalities

**Authentication**: JWT-based auth with Redis sessions, HttpOnly cookies

**Monitoring**: Scheduled HTTP health checks, response time tracking, uptime calculation

**Incidents**: Automatic incident creation on downtime, resolution on recovery

**Dashboard**: Real-time statistics, monitor management, activity timeline

### User Journey

1. **Register** → Create account with email/password
2. **Login** → JWT token in HttpOnly cookie, Redis session created
3. **Add Monitor** → Enter website URL and check interval
4. **Monitor Checks** → Background worker performs HTTP checks every 5 minutes
5. **View Dashboard** → See uptime %, response times, incident history
6. **Manage Monitors** → Pause, resume, edit, or delete monitors

## Development Journey

**Phase 1** (Dec 2, 2026): Frontend separation, removed localStorage tokens, added Axios withCredentials

**Phase 2** (Dec 3, 2026): Spring Boot backend with JWT authentication, HttpOnly cookies, CSRF protection

**Phase 3** (Dec 3, 2026): Fixed Redis session deserialization (LinkedHashMap → convertValue)

**Phase 4** (Dec 3, 2026): Supabase PostgreSQL integration replacing in-memory storage

**Phase 5** (Dec 3, 2026): Complete monitoring engine with SSRF protection and state machine

**Phase 6** (Dec 8, 2026): Fixed @EnableScheduling missing, monitors now execute checks

**Phase 7** (Dec 9, 2026): Fixed timestamp handling (LocalDateTime → Instant) for UTC consistency

## Problems and Solutions

**Monitoring Not Executing** → @EnableScheduling missing → Added annotation → Monitors work

**Redis Session Deserialization** → LinkedHashMap type mismatch → Added convertValue → Sessions work

**Production Timestamps Stale** → LocalDateTime lost timezone → Converted to Instant → UTC timestamps work

## Architecture Overview

```mermaid
graph LR
    React[Axios] -->|HTTPS| SpringBoot[Spring Boot API]
    SpringBoot -->|JPA| Supabase[(Supabase PostgreSQL)]
    SpringBoot -->|Session| Redis[(Redis)]
    Worker[Monitoring Worker] -->|JPA| Supabase
    Worker -->|Session| Redis
    React --> Vercel[Vercel]
    SpringBoot --> Render[Render]
    Worker --> Render
```

### Technology Selection

- **React + Spring Boot**: Separation of concerns, industry standard
- **JWT + Redis**: Stateless auth with revocation capability
- **Supabase**: Managed PostgreSQL with automatic backups
- **Vercel + Render**: Easy deployment with free tiers

## Status Classification

**Implemented and Verified**: JWT auth, Redis sessions, Supabase integration, monitoring engine, SSRF protection

**Partially Implemented**: User preferences table (schema exists, no UI)

**Future Development**: Email/SMS alerts, custom thresholds, webhooks, SSL monitoring

---

For detailed architecture, see [ARCHITECTURE.md](./ARCHITECTURE.md)
