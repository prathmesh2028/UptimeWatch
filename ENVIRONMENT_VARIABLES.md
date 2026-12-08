# UptimeWatch Environment Variables

This document describes all environment variables used by UptimeWatch.

## Database Configuration

### Supabase PostgreSQL

```bash
SUPABASE_DB_URL=postgresql://user:password@host:port/database
```

Required for both API and Worker modes. Connection string to your Supabase PostgreSQL database.

## Redis Configuration

### Redis for JWT Session Management

```bash
REDIS_URL=redis://host:port
```

Required for both API and Worker modes. Connection string to your Redis instance (e.g., Render Redis).

## Authentication

### JWT Configuration

```bash
UPTIMEWATCH_JWT_SECRET=your-secret-key-here
```

Required for both modes. Secret key used to sign and verify JWT tokens. Should be a secure random string.

```bash
jwt.expiration=1800000
```

Optional. JWT expiration time in milliseconds (default: 30 minutes).

## CORS Configuration

```bash
APP_CORS_ALLOWED_ORIGINS=https://your-frontend-domain.com,https://another-domain.com
```

Required for API mode. Comma-separated list of allowed frontend origins.

## Cookie Configuration

```bash
app.auth.cookie.secure=true
app.auth.cookie.same-site=Lax
```

Optional. Cookie security settings. Use `true` for secure (HTTPS) and `Lax` or `Strict` for SameSite.

## Monitoring Configuration

### Worker Mode Toggle

```bash
MONITORING_WORKER_ENABLED=false
```

- `false` (default): API mode only, no monitoring scheduler
- `true`: Worker mode, runs monitoring scheduler

### Check Interval Configuration

```bash
MONITORING_CHECK_INTERVAL_DEFAULT=300
```

Default check interval in seconds (default: 300 seconds / 5 minutes).

```bash
MONITORING_MIN_CHECK_INTERVAL=60
```

Minimum allowed check interval in seconds (default: 60 seconds).

### Timeout Configuration

```bash
MONITORING_TIMEOUT_SECONDS=10
```

Default HTTP request timeout in seconds (default: 10 seconds).

```bash
MONITORING_MAX_TIMEOUT_SECONDS=30
```

Maximum allowed timeout in seconds (default: 30 seconds).

### Redirect Configuration

```bash
MONITORING_MAX_REDIRECTS=5
```

Maximum number of HTTP redirects to follow (default: 5).

### Worker Configuration

```bash
MONITORING_BATCH_SIZE=25
```

Number of monitors to claim per batch (default: 25).

```bash
MONITORING_WORKER_CONCURRENCY=10
```

Number of concurrent health checks (default: 10).

```bash
MONITORING_POLL_INTERVAL_MS=5000
```

Worker polling interval in milliseconds (default: 5000ms / 5 seconds).

### Retention Configuration

```bash
MONITORING_CHECK_RETENTION_DAYS=30
```

Number of days to retain check history (default: 30 days).

## Server Configuration

```bash
PORT=8080
```

Server port (default: 8080).

## Development vs Production

### Development

```bash
MONITORING_WORKER_ENABLED=false
SUPABASE_DB_URL=postgresql://localhost:5432/uptimewatch
REDIS_URL=redis://localhost:6379
UPTIMEWATCH_JWT_SECRET=dev-secret-key
APP_CORS_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:3001
app.auth.cookie.secure=false
app.auth.cookie.same-site=Lax
```

### Production (Render)

```bash
# API Web Service
MONITORING_WORKER_ENABLED=false
SUPABASE_DB_URL=<your-supabase-url>
REDIS_URL=<your-render-redis-url>
UPTIMEWATCH_JWT_SECRET=<your-production-secret>
APP_CORS_ALLOWED_ORIGINS=https://your-vercel-app.vercel.app
app.auth.cookie.secure=true
app.auth.cookie.same-site=None

# Background Worker
MONITORING_WORKER_ENABLED=true
SUPABASE_DB_URL=<same-as-api>
REDIS_URL=<same-as-api>
UPTIMEWATCH_JWT_SECRET=<same-as-api>
MONITORING_CHECK_INTERVAL_DEFAULT=300
MONITORING_TIMEOUT_SECONDS=10
MONITORING_BATCH_SIZE=25
MONITORING_WORKER_CONCURRENCY=10
MONITORING_POLL_INTERVAL_MS=5000
MONITORING_CHECK_RETENTION_DAYS=30
```

## Security Notes

1. Never commit environment variables to version control
2. Use strong, random secrets for JWT_SECRET
3. Use HTTPS in production (set cookie.secure=true)
4. Restrict CORS origins to your actual frontend domains
5. Use Supabase connection strings with SSL enabled
