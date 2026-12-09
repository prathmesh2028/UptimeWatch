# UptimeWatch System Architecture

## Overall Architecture

```mermaid
graph TB
    Browser[Browser] --> React[React.js]
    React --> Axios[Axios]
    Axios -->|HTTP| SpringBoot[Spring Boot API]
    SpringBoot --> SpringSecurity[Spring Security]
    SpringSecurity --> RedisSession[Redis Session]
    SpringBoot -->|JPA| Supabase[(Supabase PostgreSQL)]
    Scheduler[Scheduler] --> Worker[Worker]
    Worker --> HTTP[HTTP Client]
    Worker -->|JPA| Supabase
    Worker -->|Session| Redis
    React --> Vercel[Vercel]
    SpringBoot --> Render[Render]
    Worker --> Render
```

## Component Responsibilities

| Component | Responsibility |
|-----------|---------------|
| React.js | UI rendering, state management, API calls |
| Axios | HTTP client with cookie/CSRF support |
| Spring Boot API | REST endpoints, business logic, authentication |
| Spring Security | JWT validation, security filter chain |
| Redis Session | Active session allowlist, token revocation |
| Monitoring Worker | Background health checks, independent execution |
| HTTP Client | Performs actual HTTP requests to websites |
| Supabase PostgreSQL | Persistent data storage |
| Redis | JWT session storage |
| Vercel | Frontend hosting |
| Render | Backend API and worker hosting |

## Authentication Flow

```mermaid
sequenceDiagram
    User->>React: Login
    React->>API: POST /api/auth/login
    API->>Supabase: Find user
    API->>API: Verify password (BCrypt)
    API->>API: Generate JWT
    API->>Redis: Store session
    API-->>React: JWT cookie
    React->>User: Dashboard
```

**Steps**: User → Verify credentials → Generate JWT → Store in Redis → Set HttpOnly cookie → Access protected routes

## Monitoring Workflow

```mermaid
graph TB
    Monitors[(Monitors)] --> Scheduler[Scheduler<br/>@Scheduled 5s]
    Scheduler --> Claim[Claim Service<br/>SKIP LOCKED]
    Claim --> Worker[Worker<br/>Thread Pool 10]
    Worker --> HTTP[HTTP Client]
    HTTP --> Validator[SSRF Validator]
    HTTP --> Web[Website]
    Web --> HTTP
    HTTP --> Persistence[Result Persistence]
    Persistence --> Checks[(Monitor Checks)]
    Persistence --> State[State Machine]
    State --> Incidents[(Incidents)]
```

**Steps**: Monitor created → Scheduler polls every 5s → Claims with SKIP LOCKED → Executes HTTP check → Validates URL → Persists result → Updates state → Creates/resolves incident → Dashboard updates

## Deployment Architecture

```mermaid
graph TB
    Vercel[Vercel Frontend] -->|API Calls| RenderAPI[Render API]
    RenderAPI -->|Session| RenderRedis[Render Redis]
    RenderAPI -->|Data| Supabase[(Supabase)]
    RenderWorker[Render Worker] -->|Session| RenderRedis
    RenderWorker -->|Data| Supabase
    RenderWorker -->|Checks| Websites[Websites]
```

| Platform | Service | Mode |
|----------|---------|------|
| Vercel | React Frontend | Production |
| Render | Spring Boot API | MONITORING_WORKER_ENABLED=false |
| Render | Monitoring Worker | MONITORING_WORKER_ENABLED=true |
| Render | Redis | Session storage |
| Supabase | PostgreSQL | Data storage |

## Local vs Production

| Aspect | Local | Production |
|--------|-------|------------|
| Frontend URL | http://localhost:5173 | https://your-app.vercel.app |
| Cookie Secure | false | true |
| Cookie SameSite | Lax | None |
| Redis | Docker redis://localhost:6379 | Render rediss://... |
| JVM Timezone | System default | UTC (via JAVA_OPTS) |

## Failure Scenarios

**Redis Down** → Login fails, sessions invalid → Restore Redis, users re-login

**Supabase Down** → All data operations fail → Restore Supabase, check logs

**JWT Expires** → 401 Unauthorized → User logs in again

**Worker Stops** → No checks, stale dashboard → Restart worker, checks resume

**Monitor Paused** → No checks, status PAUSED → User resumes, checks continue

---

For JWT details, see [JWT.md](./JWT.md)
