# Database and Data Model

## Supabase Overview

**What is Supabase?** Managed PostgreSQL database with automatic backups and connection pooling.

**Why Supabase?** No self-hosting, automatic backups, free tier, works with Flyway and JDBC.

**How Spring Boot Connects**: JDBC URL format: `jdbc:postgresql://host:5432/postgres?user=user&password=pass&currentSchema=uptimewatch`

**Configuration**: `backend/src/main/resources/application.yml` with HikariCP connection pool (max 10 connections)

## Database Schema

### Entity Relationships

```mermaid
erDiagram
    users ||--o{ monitors : "owns"
    users ||--o{ activity_events : "performs"
    users ||--o{ monitor_checks : "owns"
    users ||--o{ incidents : "owns"
    monitors ||--o{ activity_events : "related to"
    monitors ||--o{ monitor_checks : "checked"
    monitors ||--o{ incidents : "has"
```

### Tables

| Table | Purpose | Key Fields |
|-------|---------|------------|
| **users** | User accounts | id (UUID), email, password_hash, created_at |
| **monitors** | Website monitors | id, user_id (FK), url, status, enabled, next_check_at |
| **activity_events** | Activity log | id, user_id (FK), monitor_id (FK), event_type, message |
| **monitor_checks** | Check results | id, monitor_id (FK), checked_at, result, response_time_ms |
| **incidents** | Downtime incidents | id, monitor_id (FK), status, started_at, resolved_at |
| **user_preferences** | User settings | id, user_id (FK), timezone |
| **worker_heartbeat** | Worker health | id, worker_id, status, last_heartbeat_at |

### Key Constraints

- **Primary Keys**: All tables use UUID (gen_random_uuid())
- **Foreign Keys**: user_id → users.id, monitor_id → monitors.id (CASCADE delete)
- **Unique**: email (case-insensitive), (user_id, normalized_url) for monitors
- **Check**: status IN ('PENDING', 'UP', 'DOWN', 'PAUSED'), check_interval >= 60s

## Data Flows

### Registration

```mermaid
sequenceDiagram
    React->>API: POST /api/auth/register
    API->>Supabase: Check duplicate email
    API->>Supabase: Create user (BCrypt hash)
    API->>API: Generate JWT
    API->>Redis: Store session
    API-->>React: JWT cookie
```

### Monitor Creation

```mermaid
sequenceDiagram
    React->>API: POST /api/monitors
    API->>Supabase: Check duplicate URL (user-scoped)
    API->>Supabase: Create monitor
    API->>Supabase: Create activity event
    API-->>React: Monitor data
```

### Check Persistence

```mermaid
sequenceDiagram
    Worker->>Supabase: Save monitor check
    Worker->>Supabase: Update monitor state
    Worker->>Supabase: Create/resolve incident
```

## Technologies

| Technology | Purpose |
|------------|---------|
| **JDBC** | Java database connectivity, PostgreSQL driver |
| **HikariCP** | Connection pool (max 10, min 5) |
| **Spring Data JPA** | Repository pattern, automatic queries |
| **Hibernate** | ORM, maps entities to tables |
| **Flyway** | Database migrations (V1-V10) |

## Redis vs Supabase

| Component | Technology | Responsibility |
|-----------|------------|---------------|
| **Supabase** | PostgreSQL | Persistent application data (users, monitors, checks, incidents) |
| **Redis** | Key-Value Store | Temporary JWT session data and revocation |
| **JWT** | Token Format | Signed authentication credential |

**Key**: Supabase = permanent data, Redis = temporary sessions, JWT = signed credential

## Security

**User Isolation**: All repository queries scoped by user_id

**Implementation**: `MonitorRepository.findByIdAndUserId(id, userId)` returns only user's monitors

**Row Level Security**: Not used (application-level isolation via repository scoping)

## Important Files

| File | Responsibility |
|------|---------------|
| `User.java`, `Monitor.java`, etc. | JPA entities |
| `UserRepository.java`, `MonitorRepository.java` | JPA repositories |
| `V1__create_uptimewatch_schema.sql` through `V10__create_worker_heartbeat_table.sql` | Flyway migrations |
| `application.yml` | Database configuration |

---

For authentication implementation, see [JWT.md](./JWT.md)
