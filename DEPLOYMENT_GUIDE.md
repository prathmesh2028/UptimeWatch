# UptimeWatch Deployment Guide

## Architecture Overview

**Shared Resources:**
- Supabase PostgreSQL Database (used by both local and production)

**Local Development:**
- Frontend: Vite dev server (localhost:5173)
- Backend: Spring Boot (localhost:8080)
- Redis: Docker Compose (localhost:6379)
- CORS: localhost origins only
- Cookies: Secure=false, SameSite=Lax

**Production:**
- Frontend: Vercel
- Backend: Render
- Redis: Render Redis
- CORS: Vercel frontend URL only
- Cookies: Secure=true, SameSite=Lax

---

## Local Development Setup

### Prerequisites
- Node.js 18+
- Java 23+
- Docker & Docker Compose
- Maven

### 1. Start Redis (Docker)
```bash
# From project root
docker-compose up -d
```

### 2. Start Backend
```bash
cd backend
.\start-backend.ps1  # Windows
# or
./start-backend.sh  # Linux/Mac
```

### 3. Start Frontend
```bash
# From project root
npm install
npm run dev
```

### 4. Access Application
- Frontend: http://localhost:5173
- Backend: http://localhost:8080
- Redis: localhost:6379

---

## Production Deployment

### Backend Deployment (Render)

#### 1. Prepare for Deployment
```bash
# Ensure backend is built and tested locally
cd backend
mvn clean package
```

#### 2. Create Render Web Service
1. Go to [Render Dashboard](https://dashboard.render.com)
2. Click "New" → "Web Service"
3. Connect your GitHub repository
4. Configure build settings:
   - **Build Command**: `mvn clean package -DskipTests`
   - **Start Command**: `java -jar target/uptimewatch-backend-1.0.0.jar`
   - **Runtime**: Docker (recommended) or Runtime environment variables

#### 3. Set Environment Variables
Copy all variables from `backend/RENDER_ENV.md` to your Render service:
- Replace `YOUR_RENDER_REDIS_URL` with your actual Redis URL
- Replace `YOUR_VERCEL_FRONTEND_URL` with your Vercel URL

#### 4. Deploy
Click "Deploy Web Service" and wait for the build to complete.

#### 5. Note Your Backend URL
After deployment, Render will provide a URL like:
```
https://uptimewatch-backend-xxxx.onrender.com
```
Save this URL for the frontend configuration.

---

### Redis Setup (Render)

#### 1. Create Redis Instance
1. Go to [Render Dashboard](https://dashboard.render.com)
2. Click "New" → "Redis"
3. Choose a plan (Free tier available)
4. Name it (e.g., `uptimewatch-redis`)
5. Click "Create Redis"

#### 2. Get Redis URL
After creation, go to the Redis instance and copy the "Internal Database URL":
```
rediss://default:password@host:port
```
Use this URL in your backend environment variables.

---

### Frontend Deployment (Vercel)

#### 1. Prepare for Deployment
```bash
# Install dependencies
npm install

# Update .env.production with your Render backend URL
# Edit .env.production and set:
VITE_API_BASE_URL=https://YOUR_RENDER_BACKEND_URL/api
```

#### 2. Deploy to Vercel
**Option A: Via Vercel CLI**
```bash
# Install Vercel CLI
npm i -g vercel

# Deploy
vercel
```

**Option B: Via Vercel Dashboard**
1. Go to [Vercel Dashboard](https://vercel.com/dashboard)
2. Click "Add New" → "Project"
3. Import your GitHub repository
4. Configure:
   - **Framework Preset**: Vite
   - **Root Directory**: `./`
   - **Build Command**: `npm run build`
   - **Output Directory**: `dist`
5. Add Environment Variable:
   - `VITE_API_BASE_URL`: Your Render backend URL
6. Click "Deploy"

#### 3. Update Backend CORS
After Vercel deployment, update your Render backend environment variable:
```
APP_CORS_ALLOWED_ORIGINS=https://YOUR_VERCEL_URL
```
Then redeploy the backend.

---

## Environment Variables Summary

### Backend Environment Variables

| Variable | Local Value | Production Value |
|----------|-------------|------------------|
| `SUPABASE_DB_URL` | Supabase pooler URL | Same as local |
| `UPTIMEWATCH_JWT_SECRET` | Your JWT secret | Same as local |
| `REDIS_URL` | `redis://localhost:6379` | Render Redis URL |
| `APP_CORS_ALLOWED_ORIGINS` | `http://localhost:3000,http://localhost:5173` | Vercel frontend URL |
| `APP_COOKIE_SECURE` | `false` | `true` |
| `APP_COOKIE_SAME_SITE` | `Lax` | `Lax` |
| `SPRING_PROFILES_ACTIVE` | `default` | `prod` |
| `PORT` | `8080` | `8080` |

### Frontend Environment Variables

| Variable | Local Value | Production Value |
|----------|-------------|------------------|
| `VITE_API_BASE_URL` | `http://localhost:8080/api` | Render backend URL |

---

## Verification

### After Deployment

1. **Test Backend Health**
   ```bash
   curl https://YOUR_RENDER_BACKEND_URL/api/health
   ```

2. **Test Frontend**
   - Visit your Vercel URL
   - Try logging in
   - Try adding a monitor

3. **Check Database**
   - Go to Supabase Dashboard
   - Verify data in `uptimewatch` schema

4. **Check Redis**
   - Go to Render Redis dashboard
   - Verify connections are active

---

## Troubleshooting

### Backend Issues

**Issue: Database connection failed**
- Check Supabase pooler URL is correct
- Verify network connectivity
- Check Render logs

**Issue: Redis connection failed**
- Verify Redis URL in environment variables
- Check Redis instance is running
- Verify firewall settings

**Issue: CORS errors**
- Check `APP_CORS_ALLOWED_ORIGINS` includes Vercel URL
- Verify `APP_COOKIE_SECURE=true` for HTTPS

### Frontend Issues

**Issue: API calls failing**
- Check `VITE_API_BASE_URL` is correct
- Verify backend is deployed and accessible
- Check browser console for errors

**Issue: Authentication not working**
- Verify backend CORS settings
- Check cookie settings (Secure=true for HTTPS)
- Verify JWT secret matches between environments

---

## Switching Between Environments

### Local Development
```bash
# Backend uses .env (default profile)
# Frontend uses .env (localhost)
```

### Production
```bash
# Backend uses SPRING_PROFILES_ACTIVE=prod
# Frontend uses .env.production (Vercel sets this automatically)
```

---

## Security Best Practices

1. **Never commit secrets to Git**
   - `.env` files are in `.gitignore`
   - Use environment variables in production

2. **Use HTTPS in Production**
   - Vercel provides HTTPS automatically
   - Render provides HTTPS automatically
   - Set `APP_COOKIE_SECURE=true`

3. **Rotate Secrets**
   - Change JWT secret periodically
   - Update database passwords

4. **Monitor Logs**
   - Check Render logs regularly
   - Monitor Supabase for unusual activity
   - Monitor Redis for connection issues

---

## Cost Estimate

**Free Tier (Monthly):**
- Render Web Service: Free (limited hours)
- Render Redis: Free (limited connections)
- Vercel: Free (unlimited bandwidth, limited builds)
- Supabase: Free tier (500MB database)

**Estimated Free Tier Usage:**
- Perfect for development and small projects
- ~100k requests/month
- ~100 active users

**Paid Tier (if needed):**
- Render Web Service: ~$7/month
- Render Redis: ~$5/month
- Vercel Pro: $20/month
- Supabase Pro: ~$25/month

---

## Support

For issues with:
- **Render**: https://render.com/docs
- **Vercel**: https://vercel.com/docs
- **Supabase**: https://supabase.com/docs
- **Docker**: https://docs.docker.com
