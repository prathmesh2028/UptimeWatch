# Quick Start Guide

## Local Development (Current Setup)

### 1. Start Redis
```bash
docker-compose up -d
```

### 2. Start Backend
```bash
cd backend
.\start-backend.ps1
```

### 3. Start Frontend
```bash
npm run dev
```

### 4. Access
- Frontend: http://localhost:5173
- Backend: http://localhost:8080

---

## Production Deployment

### Step 1: Deploy Backend to Render

1. Go to `backend/RENDER_ENV.md`
2. Copy all environment variables
3. Go to Render Dashboard → Your Web Service → Environment
4. Add all variables (replace placeholders with actual values)
5. Deploy

### Step 2: Deploy Redis to Render

1. Create Redis instance on Render
2. Copy the Redis URL
3. Update `REDIS_URL` in your Render backend environment variables
4. Redeploy backend

### Step 3: Deploy Frontend to Vercel

1. Update `.env.production` with your Render backend URL:
   ```
   VITE_API_BASE_URL=https://YOUR_RENDER_BACKEND_URL/api
   ```

2. Deploy to Vercel (via CLI or Dashboard)

3. Get your Vercel URL

### Step 4: Update Backend CORS

1. Update `APP_CORS_ALLOWED_ORIGINS` in Render with your Vercel URL
2. Redeploy backend

---

## What You Need to Provide

Please provide these URLs so I can update the configuration files:

1. **Render Backend URL** (after deployment)
   - Example: `https://uptimewatch-backend-xxxx.onrender.com`

2. **Vercel Frontend URL** (after deployment)
   - Example: `https://uptimewatch.vercel.app`

3. **Render Redis URL** (from Redis instance)
   - Example: `rediss://default:password@host:port`

Once you provide these, I'll update all configuration files with the correct values.
