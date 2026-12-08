# Render Background Worker Deployment Guide

This document describes how to deploy the UptimeWatch monitoring worker as a separate Render Background Worker.

## Overview

UptimeWatch supports two deployment modes:

1. **API Mode** (default): Runs the REST API for authentication and dashboard requests
2. **Worker Mode**: Runs the monitoring scheduler to perform health checks

Both modes connect to the same Supabase database and Redis instance.

## Architecture

```
Vercel (Frontend)
    ↓
Render Web Service (API Mode)
    ↓
Supabase PostgreSQL ← Render Background Worker (Worker Mode)
    ↓
Render Redis (Session Management)
```

## Environment Variables

### Required for Both Modes

```bash
# Supabase Database
SUPABASE_DB_URL=postgresql://user:password@host:port/database

# Redis
REDIS_URL=redis://host:port

# JWT
UPTIMEWATCH_JWT_SECRET=your-secret-key

# CORS
APP_CORS_ALLOWED_ORIGINS=https://your-vercel-app.vercel.app
```

### Required for Worker Mode Only

```bash
# Enable Monitoring Worker
MONITORING_WORKER_ENABLED=true

# Monitoring Configuration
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

### Required for API Mode Only

```bash
# Disable Monitoring Worker (default)
MONITORING_WORKER_ENABLED=false
```

## Deployment Steps

### 1. Deploy API Web Service (if not already deployed)

Use the existing Render Web Service configuration. Set:

```bash
MONITORING_WORKER_ENABLED=false
```

### 2. Create Render Background Worker

1. Go to Render Dashboard
2. Click "New +" → "Background Worker"
3. Connect to the same Git repository
4. Set root directory to `backend`
5. Configure environment variables (see above)
6. Set `MONITORING_WORKER_ENABLED=true`
7. Deploy

### 3. Build Command

```bash
mvn clean package -DskipTests
```

### 4. Start Command

```bash
java -jar target/uptimewatch-backend-1.0.0.jar
```

## Local Development

### Running API Mode

```bash
cd backend
mvn spring-boot:run
```

With environment:
```bash
MONITORING_WORKER_ENABLED=false
```

### Running Worker Mode

```bash
cd backend
mvn spring-boot:run
```

With environment:
```bash
MONITORING_WORKER_ENABLED=true
```

### Running Both Modes Locally

For local testing, you can run both modes simultaneously in separate terminals:

**Terminal 1 (API):**
```bash
cd backend
MONITORING_WORKER_ENABLED=false mvn spring-boot:run
```

**Terminal 2 (Worker):**
```bash
cd backend
MONITORING_WORKER_ENABLED=true mvn spring-boot:run
```

## Important Notes

1. **Shared Database**: Both services connect to the same Supabase database. The worker reads and writes to the monitors, monitor_checks, and incidents tables.

2. **Shared Redis**: Both services use the same Redis instance for JWT session management.

3. **No Duplicate Scheduling**: The API mode (`MONITORING_WORKER_ENABLED=false`) does not run the monitoring scheduler. Only the worker mode runs it.

4. **Lease Management**: The worker uses PostgreSQL row locking with `FOR UPDATE SKIP LOCKED` to safely claim monitors. Multiple worker instances can run concurrently without conflicts.

5. **Graceful Shutdown**: The worker will complete in-progress checks before shutting down.

6. **Worker Plan**: Use a paid Render plan for the worker to ensure it stays running continuously. Free web services spin down after 15 minutes of inactivity.

## Monitoring Worker Behavior

- Polls every 5 seconds for due monitors
- Claims up to 25 monitors per batch
- Executes up to 10 checks concurrently
- Stores results in Supabase
- Records incidents on confirmed downtime
- Cleans up old check records (30-day retention)

## Verification

After deployment:

1. Check worker logs for "Monitoring scheduler execution started"
2. Create a monitor in the dashboard
3. Verify status changes from PENDING to UP after the first check
4. Verify response times are recorded
5. Verify dashboard statistics update
