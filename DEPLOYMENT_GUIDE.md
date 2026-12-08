# UptimeWatch - Production Deployment Guide

This guide covers deploying UptimeWatch to production using:
- **Vercel** for the React frontend
- **Render** for the Spring Boot backend API
- **Render** for the monitoring background worker
- **Supabase** for PostgreSQL database
- **Render Redis** for session management

## Prerequisites

Before deploying, ensure you have:
- A GitHub repository with the UptimeWatch code
- A Supabase project with PostgreSQL database
- A Render account (free tier available)
- A Vercel account (free tier available)

## Step 1: Prepare Your Code for Deployment

### 1.1 Update `.gitignore`

Ensure your `.gitignore` includes:
```
# Environment variables
.env
.env.local
.env.*.local
backend/.env
backend/.env.local
backend/.env.production
```

### 1.2 Push Code to GitHub

```bash
git add .
git commit -m "Prepare for production deployment"
git push origin main
```

## Step 2: Deploy Database (Supabase)

### 2.1 Create Supabase Project

1. Go to [supabase.com](https://supabase.com)
2. Create a new project
3. Wait for the database to be provisioned
4. Note your database credentials

### 2.2 Get Database Connection String

1. Go to your Supabase project settings
2. Navigate to Database > Connection String
3. Copy the Session pooler connection string (IPv4 compatible)
4. Format: `jdbc:postgresql://<host>:5432/postgres?user=<user>&password=<password>&currentSchema=uptimewatch`

### 2.3 Run Flyway Migrations

The first time you deploy, Flyway will automatically run migrations on startup. Alternatively, you can run them manually:

```bash
cd backend
mvn flyway:migrate
```

## Step 3: Deploy Redis (Render)

### 3.1 Create Redis Instance

1. Go to [render.com](https://render.com)
2. Click "New +" → "Redis"
3. Name: `uptimewatch-redis`
4. Select free tier
5. Click "Create Redis"

### 3.2 Get Redis URL

1. Go to your Redis instance
2. Copy the "Internal Redis URL" or "External Redis URL"
3. Format: `rediss://<user>:<password>@<host>:<port>`

## Step 4: Deploy Backend API (Render)

### 4.1 Create Web Service

1. Go to Render dashboard
2. Click "New +" → "Web Service"
3. Connect your GitHub repository
4. Select the repository and branch (main)
5. Configure:

**Build & Deploy:**
- Name: `uptimewatch-api`
- Environment: Java
- Build Command: `mvn clean package -DskipTests`
- Start Command: `java -jar target/uptimewatch-backend-1.0.0.jar`

**Root Directory:** `backend`

### 4.2 Set Environment Variables

Add the following environment variables in the Render dashboard:

| Variable | Value | Notes |
|----------|-------|-------|
| `SUPABASE_DB_URL` | Your Supabase connection string | From Step 2.2 |
| `UPTIMEWATCH_JWT_SECRET` | Generate with `openssl rand -base64 32` | Keep this secret |
| `REDIS_URL` | Your Render Redis URL | From Step 3.2 |
| `APP_CORS_ALLOWED_ORIGINS` | `https://your-frontend.vercel.app` | Update after deploying frontend |
| `APP_COOKIE_SECURE` | `true` | Production requires HTTPS |
| `APP_COOKIE_SAME_SITE` | `None` | For cross-domain cookies |
| `PORT` | `8080` | Default port |
| `SPRING_PROFILES_ACTIVE` | `default` | Default profile |
| `MONITORING_WORKER_ENABLED` | `false` | **IMPORTANT: Disabled for API service** |
| `MONITORING_POLL_INTERVAL_MS` | `5000` | 5 seconds |
| `MONITORING_BATCH_SIZE` | `25` | Max monitors per cycle |
| `MONITORING_WORKER_CONCURRENCY` | `10` | Max parallel checks |
| `MONITORING_TIMEOUT_SECONDS` | `10` | HTTP timeout |
| `MONITORING_MAX_REDIRECTS` | `5` | Max redirects |
| `MONITORING_CHECK_INTERVAL_DEFAULT` | `300` | Default interval (5 min) |
| `MONITORING_MIN_CHECK_INTERVAL` | `60` | Minimum interval (1 min) |
| `MONITORING_MAX_TIMEOUT_SECONDS` | `30` | Max timeout |
| `MONITORING_CHECK_RETENTION_DAYS` | `30` | Retention period |

### 4.3 Deploy

Click "Create Web Service" and wait for deployment to complete.

Note the service URL: `https://uptimewatch-api.onrender.com`

## Step 5: Deploy Monitoring Worker (Render)

### 5.1 Create Background Worker

1. Go to Render dashboard
2. Click "New +" → "Background Worker"
3. Connect your GitHub repository
4. Select the repository and branch (main)
5. Configure:

**Build & Deploy:**
- Name: `uptimewatch-monitoring-worker`
- Environment: Java
- Build Command: `mvn clean package -DskipTests`
- Start Command: `java -jar target/uptimewatch-backend-1.0.0.jar`

**Root Directory:** `backend`

### 5.2 Set Environment Variables

Use the **same values** as the API service for all variables, except:

| Variable | Value | Notes |
|----------|-------|-------|
| `MONITORING_WORKER_ENABLED` | `true` | **IMPORTANT: Enabled for worker** |

All other variables should match the API service exactly.

### 5.3 Deploy

Click "Create Background Worker" and wait for deployment to complete.

## Step 6: Deploy Frontend (Vercel)

### 6.1 Create Vercel Project

1. Go to [vercel.com](https://vercel.com)
2. Click "Add New..." → "Project"
3. Import your GitHub repository
4. Configure:

**Build & Development Settings:**
- Framework Preset: Vite
- Root Directory: `./` (project root)
- Build Command: `npm run build`
- Output Directory: `dist`

### 6.2 Set Environment Variables

Add the following environment variable:

| Variable | Value | Notes |
|----------|-------|-------|
| `VITE_API_BASE_URL` | `https://uptimewatch-api.onrender.com/api` | Your backend API URL |

### 6.3 Deploy

Click "Deploy" and wait for deployment to complete.

Note the frontend URL: `https://your-project.vercel.app`

## Step 7: Update CORS Configuration

### 7.1 Update Backend API CORS

1. Go to your Render API service
2. Edit environment variables
3. Update `APP_CORS_ALLOWED_ORIGINS` to your Vercel frontend URL:
   ```
   https://your-project.vercel.app
   ```
4. Save and redeploy

### 7.2 Update Worker CORS (Optional)

The worker doesn't need CORS, but you should update it for consistency:

1. Go to your Render Worker service
2. Edit environment variables
3. Update `APP_CORS_ALLOWED_ORIGINS` to your Vercel frontend URL
4. Save and redeploy

## Step 8: Verify Deployment

### 8.1 Check Backend API

```bash
curl https://uptimewatch-api.onrender.com/api/health
```

Expected response: `{"status":"ok"}`

### 8.2 Check Worker Logs

1. Go to Render dashboard
2. Navigate to `uptimewatch-monitoring-worker`
3. Click "Logs"
4. Look for:
   ```
   MONITORING_WORKER_ENABLED - true
   MONITORING_SCHEDULER_INITIALIZED
   MONITORING_POLLING_STARTED
   ```

### 8.3 Check Frontend

1. Open your Vercel frontend URL
2. Try to login
3. Create a monitor
4. Verify it transitions from PENDING to UP/DOWN

## Step 9: Monitor Worker Health

### 9.1 Check Worker Heartbeat

Run this SQL query in your Supabase SQL editor:

```sql
SELECT worker_id, instance_id, status, started_at, last_heartbeat_at, last_poll_at,
       total_checks_completed, total_checks_failed, enabled_monitors_count, due_monitors_count
FROM uptimewatch.worker_heartbeat
ORDER BY last_heartbeat_at DESC
LIMIT 1;
```

You should see:
- `status`: `RUNNING`
- `last_heartbeat_at`: Recent timestamp (within last 30 seconds)
- `total_checks_completed`: Increasing over time

### 9.2 Check Monitor State

```sql
SELECT id, name, url, status, enabled, last_checked_at, last_response_time_ms, next_check_at
FROM uptimewatch.monitors
ORDER BY created_at DESC;
```

You should see:
- Monitors with status `UP` or `DOWN` (not `PENDING`)
- `last_checked_at` with recent timestamps
- `next_check_at` scheduled in the future

## Troubleshooting

### Backend API Not Starting

**Issue:** Deployment fails or service crashes

**Solutions:**
1. Check Render logs for error messages
2. Verify all environment variables are set
3. Ensure database connection string is correct
4. Check Redis URL is accessible

### Worker Not Executing Checks

**Issue:** Monitors remain in PENDING state

**Solutions:**
1. Verify `MONITORING_WORKER_ENABLED=true` in worker env vars
2. Check worker logs for initialization messages
3. Verify database connection works
4. Check worker heartbeat table in database

### CORS Errors

**Issue:** Frontend cannot connect to backend

**Solutions:**
1. Verify `APP_CORS_ALLOWED_ORIGINS` includes your Vercel URL
2. Ensure `APP_COOKIE_SECURE=true` for production
3. Set `APP_COOKIE_SAME_SITE=None` for cross-domain
4. Check browser console for specific CORS errors

### Authentication Issues

**Issue:** Login fails or sessions don't persist

**Solutions:**
1. Verify `UPTIMEWATCH_JWT_SECRET` matches between API and worker
2. Check Redis is accessible from both services
3. Verify Redis URL format is correct
4. Check browser cookies are being set

## Scaling Considerations

### Backend API Scaling

- Start with free tier (512 MB RAM)
- Upgrade to Standard (2 GB RAM) if needed
- Consider adding multiple instances with load balancer

### Worker Scaling

- Start with free tier (512 MB RAM)
- Upgrade to Standard (2 GB RAM) for more concurrent checks
- Increase `MONITORING_WORKER_CONCURRENCY` if you have more RAM
- Consider multiple workers for high-volume monitoring

### Database Scaling

- Supabase free tier: 500 MB database
- Upgrade to Pro tier for more storage and connections
- Use connection pooling for better performance

## Security Checklist

- [ ] All environment variables are set in Render/Vercel dashboards
- [ ] `.env` files are in `.gitignore`
- [ ] No secrets committed to GitHub
- [ ] `APP_COOKIE_SECURE=true` in production
- [ ] `APP_COOKIE_SAME_SITE=None` for cross-domain
- [ ] CORS origins are restricted to your frontend domain
- [ ] Database uses connection pooling
- [ ] Redis is configured with TLS
- [ ] JWT secret is cryptographically secure
- [ ] Worker heartbeat is being updated regularly

## Maintenance

### Monitor Worker Health

Check worker heartbeat daily:
```sql
SELECT * FROM uptimewatch.worker_heartbeat WHERE status = 'RUNNING';
```

### Clean Up Old Check Records

Flyway migration V8 doesn't include automatic cleanup. You can add a scheduled cleanup later or manually run:

```sql
DELETE FROM uptimewatch.monitor_checks
WHERE created_at < NOW() - INTERVAL '30 days';
```

### Monitor Database Size

```sql
SELECT schemaname, tablename,
       pg_size_pretty(pg_total_relation_size(schemaname||'.'||tablename)) AS size
FROM pg_tables
WHERE schemaname = 'uptimewatch'
ORDER BY pg_total_relation_size(schemaname||'.'||tablename) DESC;
```

## Cost Estimation

### Free Tier (Monthly)
- Render API: $0
- Render Worker: $0
- Render Redis: $0
- Vercel: $0
- Supabase: $0
- **Total: $0/month**

### Recommended Production (Monthly)
- Render API (Standard): $7
- Render Worker (Standard): $7
- Render Redis (Standard): $15
- Vercel Pro: $20
- Supabase Pro: $25
- **Total: ~$74/month**

## Next Steps

1. Set up monitoring alerts (UptimePing, Pingdom, etc.)
2. Configure automated backups (Supabase)
3. Set up log aggregation (Render logs, Vercel logs)
4. Configure error tracking (Sentry, etc.)
5. Set up CI/CD pipeline (GitHub Actions)
6. Add automated tests
7. Configure SSL/TLS certificates (automatic on Vercel/Render)

## Support

For issues:
- Check Render logs
- Check Vercel logs
- Review Supabase logs
- Open an issue on GitHub
