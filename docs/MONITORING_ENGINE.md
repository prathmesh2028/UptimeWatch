# Monitoring Engine

## What is Uptime Monitoring?

Website uptime monitoring continuously checks if websites are accessible and responding correctly. Health checks measure HTTP status codes, response times, and detect downtime.

## Monitoring Worker

**Why Independent?** Runs without browser, checks at regular intervals, scales separately from API

**Two Modes**:
- API Mode: `MONITORING_WORKER_ENABLED=false` (REST endpoints only)
- Worker Mode: `MONITORING_WORKER_ENABLED=true` (monitoring scheduler only)

## Monitoring Workflow

```mermaid
graph TB
    Monitor[Monitor Created] --> Supabase[(Supabase)]
    Supabase --> Scheduler[Scheduler<br/>@Scheduled 5s]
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

## State Machine

```mermaid
stateDiagram-v2
    [*] --> PENDING: Monitor Created
    PENDING --> UP: First success
    PENDING --> DOWN: 2 consecutive failures
    UP --> DOWN: 2 consecutive failures
    DOWN --> UP: 2 consecutive successes
    UP --> PAUSED: pause()
    DOWN --> PAUSED: pause()
    PAUSED --> PENDING: resume()
```

**Thresholds**: 2 consecutive failures = DOWN, 2 consecutive successes = UP (from DOWN)

## Execution Details

**Scheduler**: `MonitoringScheduler` runs every 5 seconds via `@Scheduled(fixedRate = 5000)`

**Claiming**: PostgreSQL `SELECT ... FOR UPDATE SKIP LOCKED` claims monitors safely (multi-instance)

**Execution**: Thread pool of 10 parallel checks, bounded by `MonitorExecutionService`

**HTTP Check**: `HttpMonitoringClient` performs GET with timeout (default 10s, max 30s)

**Validation**: `SafeUrlValidator` blocks private IPs, cloud metadata, unsafe schemes, ports 80/443 only

## Uptime Calculation

**Formula**: (Successful Checks / Total Completed Checks) × 100

**Window**: Last 30 days

**Limitation**: Sample-based, not time-based (doesn't account for actual downtime duration)

## Response Time

**Measurement**: `System.currentTimeMillis()` before and after HTTP request

**Average**: Calculated over last 24 hours for UP checks only

## Incident Management

**Creation**: On DOWN transition (after 2 failures), sets status OPEN, records started_at

**Resolution**: On UP recovery (after 2 successes), sets status RESOLVED, calculates duration_ms

**Prevention**: Partial unique index on monitor_id WHERE status = OPEN (one incident per monitor)

## SSRF Protection

**Blocked**: Private IPs (127.0.0.0/8, 10.0.0.0/8, 172.16.0.0/12, 192.168.0.0/16), cloud metadata (169.254.169.254), unsafe schemes (file://, ftp://), embedded credentials

**Validation**: DNS resolution checked before HTTP request, IP validated against blocked ranges

## Timestamp Handling

**UTC Standard**: All timestamps use `Instant` with explicit UTC timezone

**JSON Format**: ISO-8601 with `Z` suffix (e.g., `2026-12-09T12:00:00Z`)

**Frontend**: `RelativeTime.jsx` displays dynamic relative time (updates every 15s)

**JVM**: Set to UTC via `JAVA_OPTS=-Duser.timezone=UTC` in Render

## Important Files

| File | Responsibility |
|------|---------------|
| `MonitoringScheduler.java` | Background scheduler with @Scheduled |
| `MonitorClaimService.java` | PostgreSQL row locking with SKIP LOCKED |
| `MonitorExecutionService.java` | Check execution with thread pool |
| `MonitorResultPersistenceService.java` | Result persistence and state machine |
| `IncidentService.java` | Incident lifecycle management |
| `HttpMonitoringClient.java` | HTTP health check execution |
| `SafeUrlValidator.java` | SSRF protection, DNS rebinding prevention |
| `MonitorStatus.java` | Monitor status enum (PENDING, UP, DOWN, PAUSED) |

## Interview Explanation

*"UptimeWatch's monitoring engine runs as an independent background worker that polls every 5 seconds for due monitors. It uses PostgreSQL row locking with SKIP LOCKED to safely claim monitors, which prevents deadlocks in multi-worker scenarios. The worker executes HTTP GET requests with comprehensive SSRF protection, blocking private IPs and cloud metadata endpoints. A state machine with four states (PENDING, UP, DOWN, PAUSED) manages monitor status: monitors transition to DOWN after 2 consecutive failures (creating an incident) and recover to UP after 2 consecutive successes (resolving the incident). Check results and incidents are persisted to Supabase, and the worker updates a heartbeat table for operational visibility."*

---

For architecture details, see [ARCHITECTURE.md](./ARCHITECTURE.md)
