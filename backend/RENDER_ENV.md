# Render Production Environment Variables

Copy these environment variables to your Render web service.
Use the same values from your local `.env` file for SUPABASE_DB_URL and UPTIMEWATCH_JWT_SECRET.

## Required Environment Variables

### Database (Same as local)
```
SUPABASE_DB_URL=jdbc:postgresql://POOLER_HOST:5432/postgres?user=USERNAME&password=PASSWORD&currentSchema=uptimewatch
```
Copy from your local `.env` file

### JWT Secret (Same as local)
```
UPTIMEWATCH_JWT_SECRET=YOUR_JWT_SECRET_HERE
```
Copy from your local `.env` file

### Redis (Production - Render Redis)
```
REDIS_URL=YOUR_RENDER_REDIS_URL
```
Replace with your actual Render Redis connection string (e.g., `rediss://default:password@host:port`)

### CORS (Production - Vercel Frontend)
```
APP_CORS_ALLOWED_ORIGINS=https://YOUR_VERCEL_FRONTEND_URL
```
Replace with your actual Vercel URL (e.g., `https://uptimewatch.vercel.app`)

### Cookie Configuration (Production - HTTPS)
```
APP_COOKIE_SECURE=true
APP_COOKIE_SAME_SITE=Lax
```

### Spring Profile
```
SPRING_PROFILES_ACTIVE=prod
```

### Port (Render sets this automatically)
```
PORT=8080
```

---

## Setup Instructions

1. Go to your Render web service dashboard
2. Click on "Environment" tab
3. Add each environment variable from above
4. For SUPABASE_DB_URL and UPTIMEWATCH_JWT_SECRET, copy from your local `.env` file
5. Replace the placeholder values:
   - `YOUR_RENDER_REDIS_URL` → Your actual Redis URL from Render
   - `YOUR_VERCEL_FRONTEND_URL` → Your actual Vercel frontend URL
6. Deploy your backend to Render

---

## Security Note

Never commit actual secrets to Git. The local `.env` file is ignored by `.gitignore`.
Use `.env.example` as a template for required variables.
