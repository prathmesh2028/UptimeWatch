# Development, Deployment, and Testing

## Local Development Setup

### Prerequisites
- Node.js 18+, Java 23+, Maven, Docker, Git, Supabase account

### Start Redis
```powershell
docker run -d --name uptimewatch-redis -p 6379:6379 redis:7-alpine
```

### Configure Backend
Edit `backend/.env`:
```env
SUPABASE_DB_URL=jdbc:postgresql://your-supabase-host:5432/postgres?user=postgres.key&password=pass&currentSchema=uptimewatch
UPTIMEWATCH_JWT_SECRET=your-base64-secret
REDIS_URL=redis://localhost:6379
APP_CORS_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:5173
APP_COOKIE_SECURE=false
APP_COOKIE_SAME_SITE=Lax
MONITORING_WORKER_ENABLED=true
```

### Start Backend
```powershell
cd backend
.\start-backend.ps1
```

### Start Frontend
```powershell
npm run dev
```

### Access
- Frontend: http://localhost:3000
- Backend: http://localhost:8080

## Environment Variables

| Variable | Purpose | Example |
|----------|---------|---------|
| `VITE_API_BASE_URL` | Frontend API URL | `http://localhost:8080/api` |
| `SUPABASE_DB_URL` | PostgreSQL connection | JDBC URL with schema |
| `UPTIMEWATCH_JWT_SECRET` | JWT signing secret | Base64-encoded (min 256 bits) |
| `REDIS_URL` | Redis connection | `redis://localhost:6379` (local) |
| `APP_CORS_ALLOWED_ORIGINS` | Allowed frontend origins | Comma-separated URLs |
| `APP_COOKIE_SECURE` | HttpOnly Secure flag | `false` (local), `true` (prod) |
| `APP_COOKIE_SAME_SITE` | Cookie SameSite attribute | `Lax` (local), `None` (prod) |
| `MONITORING_WORKER_ENABLED` | Enable monitoring scheduler | `false` (API), `true` (worker) |

## Postman Testing

### Register
```
POST /api/auth/register
{"fullName": "Test User", "email": "test@example.com", "password": "TestPass123!"}
```

### Login
```
POST /api/auth/login
{"email": "test@example.com", "password": "TestPass123!"}
```

### Create Monitor
```
POST /api/monitors
{"name": "Google", "url": "https://google.com", "checkIntervalSeconds": 300}
```

### Get Dashboard
```
GET /api/dashboard/summary
```

## Deployment

### Vercel (Frontend)
- Connect GitHub repository
- Set `VITE_API_BASE_URL=https://uptimewatch-api.onrender.com/api`
- Deploy automatically on push

### Render API (Backend)
- Create Web Service
- Root: `backend/`
- Build: `mvn clean package -DskipTests`
- Start: `java -jar target/uptimewatch-backend-1.0.0.jar`
- Set `MONITORING_WORKER_ENABLED=false`
- Add `JAVA_OPTS=-Duser.timezone=UTC`

### Render Worker (Monitoring)
- Create Background Worker
- Same build/start as API
- Set `MONITORING_WORKER_ENABLED=true`
- Add `JAVA_OPTS=-Duser.timezone=UTC`

### Render Redis
- Create Key Value (Redis)
- Copy URL to backend environment variables

### Supabase
- Use existing project
- Copy JDBC connection string
- No additional configuration needed

## Troubleshooting

**Backend fails to start** → Check port 8080, verify SUPABASE_DB_URL, verify Redis running

**Monitoring not executing** → Verify `MONITORING_WORKER_ENABLED=true`, check for @EnableScheduling

**Frontend CORS errors** → Verify `APP_CORS_ALLOWED_ORIGINS` includes frontend URL

**Timestamps stale** → Verify `JAVA_OPTS=-Duser.timezone=UTC` in Render configuration

**Redis connection failed** → Verify Redis container running, check REDIS_URL

## Production Verification

### Check API
```bash
curl https://uptimewatch-api.onrender.com/api/health
```

### Check Worker Heartbeat
```sql
SELECT worker_id, status, last_heartbeat_at, total_checks_completed
FROM uptimewatch.worker_heartbeat
ORDER BY last_heartbeat_at DESC
LIMIT 1;
```

Expected: status=RUNNING, last_heartbeat_at recent, total_checks_completed increasing

### Check Monitor State
```sql
SELECT id, name, status, last_checked_at, next_check_at
FROM uptimewatch.monitors
ORDER BY created_at DESC;
```

Expected: status UP or DOWN (not PENDING), last_checked_at recent

---

For code navigation, see [CODEBASE_MAP.md](./CODEBASE_MAP.md)
