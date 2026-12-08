# UptimeWatch - Local Execution Instructions

## Prerequisites

1. **Java 23** or higher installed
2. **Maven** installed
3. **Node.js** and **npm** installed
4. **Docker** installed (for Redis)
5. **Supabase PostgreSQL database** configured
6. **Git** (for version control)

## Step 1: Start Redis

The application uses Redis for JWT session management. Start Redis using Docker:

```powershell
docker run -d --name uptimewatch-redis -p 6379:6379 redis:7-alpine
```

Verify Redis is running:
```powershell
docker ps
```

You should see a container named `uptimewatch-redis` with status `Up`.

## Step 2: Configure Environment Variables

The backend uses environment variables from the `.env` file in the `backend` directory.

Ensure the following variables are set in `backend/.env`:

```env
# Supabase PostgreSQL database
SUPABASE_DB_URL=jdbc:postgresql://your-supabase-host:5432/postgres?user=postgres.your-key&password=your-password&currentSchema=uptimewatch

# JWT Configuration
UPTIMEWATCH_JWT_SECRET=your-jwt-secret-here

# Redis Configuration (Local - Docker)
REDIS_URL=redis://localhost:6379

# CORS Configuration (Local development only)
APP_CORS_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:5173

# Cookie Configuration (Local - HTTP)
APP_COOKIE_SECURE=false
APP_COOKIE_SAME_SITE=Lax

# Server Port
PORT=8080

# Spring Profile (local)
SPRING_PROFILES_ACTIVE=default

# Monitoring Worker Configuration (ENABLED for local testing)
MONITORING_WORKER_ENABLED=true
```

**Important:** Set `MONITORING_WORKER_ENABLED=true` to enable the monitoring scheduler locally.

## Step 3: Start the Backend

Navigate to the backend directory and start the Spring Boot application:

```powershell
cd C:\IT\Projects\UptimeWatch\backend
.\start-backend.ps1
```

The script will:
1. Load environment variables from `.env`
2. Run Maven to compile and start the application
3. Start on port 8080

**Expected Startup Logs:**

You should see the following log markers indicating successful initialization:

```
MONITORING_WORKER_ENABLED - true
MONITORING_CONFIGURATION_LOADED - poll_interval_ms: 5000, batch_size: 25, max_concurrent_checks: 10
MONITORING_WORKER_STARTED - worker_id: worker-<uuid>
MONITORING_SCHEDULER_INITIALIZED - worker_id: worker-<uuid>
MONITORING_WORKER_HEARTBEAT_STARTED - worker_id: worker-<uuid>
MONITORING_POLLING_STARTED - interval: 5000ms
```

After a few seconds, you should see:
```
MONITORING_CLAIMED - count: <number>
MONITORING_CLAIMED_MONITORS - count: <number>
Executing check for monitor: <monitor-id>
Health check successful: <url> returned <status> in <response_time_ms>ms
Monitor transitioned from PENDING to UP: <monitor-id>
MONITORING_CHECK_COMPLETED - monitor_id: <monitor-id>, result: UP, response_time_ms: <ms>
MONITORING_BATCH_COMPLETED - processed: <number>
```

The backend will continue running. Keep this terminal open.

## Step 4: Start the Frontend

Open a new terminal and navigate to the project root:

```powershell
cd C:\IT\Projects\UptimeWatch
npm run dev
```

The frontend will start on port 3000 (or 3001 if 3000 is in use).

You should see:
```
VITE v5.4.10  ready in <time> ms
➜  Local:   http://localhost:3000/
```

## Step 5: Access the Application

1. Open your browser and navigate to `http://localhost:3000`
2. Login with your existing account
3. Navigate to the Dashboard

You should now see:
- Monitors with status UP (if they passed health checks)
- Actual last check times (not "Never")
- Actual response times (not "—")
- Monitors transitioning from PENDING to UP/DOWN

## Step 6: Verify Monitoring Execution

### Option A: Via Backend Logs

Observe the backend terminal. You should see monitoring logs every 5 seconds:

```
Monitoring scheduler execution started
MONITORING_CLAIMED - count: <number>
```

If no monitors are due:
```
No due monitors to process - enabled: <number>, due: 0
```

### Option B: Via Database Queries

If you have psql installed, connect to your Supabase database:

```bash
psql "postgresql://postgres.your-key:your-password@your-supabase-host:5432/postgres"
```

Then run:

```sql
-- Check monitor state
SELECT id, name, url, status, enabled, last_checked_at, last_response_time_ms, next_check_at
FROM uptimewatch.monitors
ORDER BY created_at DESC;

-- Check monitor checks
SELECT mc.id, m.name, mc.result, mc.response_time_ms, mc.http_status_code, mc.checked_at
FROM uptimewatch.monitor_checks mc
JOIN uptimewatch.monitors m ON mc.monitor_id = m.id
ORDER BY mc.checked_at DESC
LIMIT 20;

-- Check worker heartbeat
SELECT worker_id, instance_id, status, started_at, last_heartbeat_at, last_poll_at,
       total_checks_completed, total_checks_failed, enabled_monitors_count, due_monitors_count
FROM uptimewatch.worker_heartbeat;
```

### Option C: Via Diagnostics API

If you have admin role, access the diagnostics endpoint:

```bash
curl -H "Authorization: Bearer <your-jwt-token>" http://localhost:8080/api/admin/monitoring/diagnostics
```

Response:
```json
{
  "workerRunning": true,
  "lastHeartbeatAt": "2026-12-08T22:31:33Z",
  "lastPollAt": "2026-12-08T22:31:39Z",
  "lastCheckCompletedAt": "2026-12-08T22:27:59Z",
  "enabledMonitors": 4,
  "dueMonitors": 0,
  "leasedMonitors": 0,
  "checksCompleted": 4,
  "checksFailed": 1
}
```

## Step 7: Test End-to-End Monitoring

### Add a New Monitor

1. In the dashboard, click "Add Monitor"
2. Enter:
   - Name: `Test Monitor`
   - URL: `https://example.com`
   - Check Interval: `300` (5 minutes)
3. Click "Save"

### Verify Monitor Execution

1. Wait up to 5 seconds for the next scheduler cycle
2. Check the backend logs for:
   ```
   Executing check for monitor: <new-monitor-id>
   Performing health check for: https://example.com
   Health check successful: https://example.com returned 200 in <ms>ms
   Monitor transitioned from PENDING to UP: <new-monitor-id>
   ```
3. Refresh the dashboard
4. Verify the new monitor shows:
   - Status: UP
   - Last Check: actual timestamp (not "Never")
   - Response Time: actual measurement in ms

### Test Downtime Detection

1. Add a monitor for a non-existent domain:
   - Name: `Invalid Domain Test`
   - URL: `https://this-domain-does-not-exist-12345.com`
2. Wait for the check to execute
3. You should see:
   ```
   DNS resolution failed for URL: https://this-domain-does-not-exist-12345.com/
   MONITORING_CHECK_COMPLETED - monitor_id: <id>, result: DOWN, response_time_ms: 0
   ```
4. After 2 consecutive failures, the monitor should transition to DOWN
5. An incident should be created in the database

### Test Recovery

1. Fix the URL of the failing monitor to a valid URL
2. Wait for the next check
3. After 2 consecutive successful checks, the monitor should transition to UP
4. The incident should be resolved

## Step 8: Stop the Application

To stop the backend:
1. Go to the backend terminal
2. Press `Ctrl+C`
3. You should see:
   ```
   MONITORING_WORKER_SHUTDOWN_INITIATED
   MONITORING_WORKER_STOPPED - worker_id: worker-<uuid>
   ```

To stop the frontend:
1. Go to the frontend terminal
2. Press `Ctrl+C`

To stop Redis (optional):
```powershell
docker stop uptimewatch-redis
docker rm uptimewatch-redis
```

## Troubleshooting

### Backend Fails to Start

**Issue:** Port 8080 already in use
**Solution:** Change the PORT in `.env` or stop the process using port 8080

**Issue:** Database connection failed
**Solution:** Verify SUPABASE_DB_URL is correct and database is accessible

**Issue:** Redis connection failed
**Solution:** Verify Redis is running with `docker ps` and REDIS_URL is correct

### Monitoring Not Executing

**Issue:** No monitoring logs appear
**Solution:** Verify `MONITORING_WORKER_ENABLED=true` in `.env`

**Issue:** Monitors remain in PENDING
**Solution:** Check backend logs for errors, verify scheduler is initialized

**Issue:** No monitors are claimed
**Solution:** Verify monitors have `enabled=true` and `next_check_at` is set

### Frontend Issues

**Issue:** Cannot connect to backend
**Solution:** Verify backend is running on port 8080 and CORS is configured correctly

**Issue:** Authentication errors
**Solution:** Verify JWT secret is correct and Redis is running for session management

## Configuration Options

### Monitoring Worker Settings

Adjust these in `backend/.env`:

```env
# Polling interval (how often to check for due monitors)
MONITORING_POLL_INTERVAL_MS=5000  # 5 seconds

# Batch size (max monitors to claim per cycle)
MONITORING_BATCH_SIZE=25

# Concurrent checks (max parallel HTTP requests)
MONITORING_WORKER_CONCURRENCY=10

# HTTP timeout
MONITORING_TIMEOUT_SECONDS=10

# Max redirects
MONITORING_MAX_REDIRECTS=5
```

### Monitor-Specific Settings

When creating/editing a monitor:
- Check Interval: Minimum 60 seconds, default 300 seconds
- Timeout: Maximum 30 seconds, must be less than check interval
- Expected Status Range: Default 200-399

## Production Deployment Considerations

For production deployment on Render:

1. **API Web Service** (Current)
   - Set `MONITORING_WORKER_ENABLED=false`
   - Serves REST APIs only
   - No monitoring scheduler

2. **Background Worker** (New)
   - Set `MONITORING_WORKER_ENABLED=true`
   - Runs monitoring scheduler only
   - No HTTP traffic
   - Uses same database and Redis

This separation allows independent scaling of API and monitoring workloads.

## Additional Resources

- **Monitoring Fix Report:** See `MONITORING_FIX_REPORT.md` for detailed diagnosis and changes
- **API Documentation:** See backend code for endpoint details
- **Database Schema:** See `backend/src/main/resources/db/migration/` for Flyway migrations
