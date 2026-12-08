# Local Testing Guide for Supabase Integration

## Prerequisites

- Docker Desktop installed and running
- Java 23 installed
- Maven installed
- Node.js and npm installed
- Supabase project created

## Step 1: Configure Supabase Connection

**Option A: Test with Supabase (Recommended for full testing)**

1. Open `backend/.env` in your editor
2. Replace the `SUPABASE_DB_URL` with your actual Supabase JDBC connection string (you've already done this!)
3. Ensure `SPRING_PROFILES_ACTIVE=database` is set

**Option B: Test without Supabase (Quick test of existing functionality)**

If you want to test the application without setting up Supabase first:

1. Open `backend/.env`
2. Comment out or remove the `SPRING_PROFILES_ACTIVE=database` line
3. The application will use in-memory storage instead
4. You can test the existing authentication and UI functionality
5. Later, you can enable the database profile for full persistence testing

**To get your connection string:**
- Go to Supabase Dashboard → Settings → Database
- Scroll to "Connection string" section
- Select "JDBC" from dropdown
- Copy the connection string
- **Important**: If your password contains special characters like `@`, `:`, `/`, `?`, `#`, `[`, `]`, you must URL-encode them

**Example of what you should replace:**
```
# BEFORE:
SUPABASE_DB_URL=jdbc:postgresql://db.YOUR-PROJECT-REF.supabase.co:5432/postgres?user=postgres&password=YOUR-PASSWORD

# AFTER (with your actual values):
SUPABASE_DB_URL=jdbc:postgresql://db.abc123xyz.supabase.co:5432/postgres?user=postgres&password=MySecurePassword123
```

**URL Encoding Special Characters:**
If your password is `P@ssw0rd!`, you need to encode it as `P%40ssw0rd%21`
You can use an online URL encoder or PowerShell:
```powershell
[System.Web.HttpUtility]::UrlEncode("P@ssw0rd!")
```

## Step 2: Start Redis

Open a terminal in the project root and run:

```bash
docker-compose up -d redis
```

Verify Redis is running:
```bash
docker-compose ps
```

You should see the redis container as "running".

## Step 3: Start the Backend

**For Windows PowerShell:**

First, load the environment variables from .env file, then start the backend:

```powershell
# Navigate to backend directory
cd backend

# Load environment variables from .env file
Get-Content .env | ForEach-Object {
    if ($_ -match '^([^#]+)=(.*)$') {
        $name = $matches[1].Trim()
        $value = $matches[2].Trim()
        [Environment]::SetEnvironmentVariable($name, $value, "Process")
    }
}

# Start Spring Boot
mvn spring-boot:run
```

**Or run all at once:**
```powershell
cd backend; Get-Content .env | ForEach-Object { if ($_ -match '^([^#]+)=(.*)$') { [Environment]::SetEnvironmentVariable($matches[1].Trim(), $matches[2].Trim(), "Process") } }; mvn spring-boot:run
```

**What to expect:**
- Maven will download dependencies (first time only)
- Spring Boot will start
- Flyway will automatically run migrations
- You should see logs showing:
  - Database connection successful
  - Flyway migrations executed (V1 through V5)
  - Tables created in uptimewatch schema
  - Redis connection successful
  - Server started on port 8080

**If you see errors:**
- Check that SUPABASE_DB_URL is correct
- Verify your Supabase project is active
- Check that Redis is running
- Ensure no other process is using port 8080

## Step 4: Verify Database Migrations

1. Go to your Supabase Dashboard
2. Navigate to **Table Editor**
3. Select the **uptimewatch** schema
4. You should see these tables:
   - `users`
   - `monitors`
   - `activity_events`
   - `user_preferences`

If you don't see the uptimewatch schema, check the backend logs for Flyway errors.

## Step 5: Start the Frontend

Open a new terminal in the project root:

```bash
npm install
npm run dev
```

The frontend should start on http://localhost:5173 (or 3000).

## Step 6: Test the Complete Flow

### Test 1: User Registration

1. Open http://localhost:5173 in your browser
2. Click "Sign up"
3. Fill in the form:
   - Full Name: Test User
   - Email: test@example.com
   - Password: TestPass123!
4. Click "Sign up"

**Verify:**
- You should be redirected to the dashboard
- Check Supabase Table Editor → users table
- You should see a new user record
- Verify password_hash is NOT plaintext (should be BCrypt hash)
- Verify email is stored in lowercase

### Test 2: Create a Monitor

1. On the dashboard, click "Add Monitor"
2. Fill in:
   - Name: Google
   - URL: https://google.com/
3. Click "Add Monitor"

**Verify:**
- Monitor appears in the dashboard
- Check Supabase Table Editor → monitors table
- You should see the monitor record
- Check activity_events table
- You should see a MONITOR_CREATED event

### Test 3: Verify Persistence

1. Refresh the browser page
2. The monitor should still be there
3. Open browser DevTools → Application → Cookies
4. You should see UPTIMEWATCH_ACCESS_TOKEN cookie (HttpOnly)

### Test 4: Update Monitor

1. Click on the monitor
2. Click "Edit"
3. Change name to "Google Search"
4. Click "Save"

**Verify:**
- Monitor name updated in dashboard
- Check monitors table in Supabase
- Updated name should be there
- Check activity_events table
- You should see a MONITOR_UPDATED event

### Test 5: Delete Monitor

1. Click on the monitor
2. Click "Delete"
3. Confirm deletion

**Verify:**
- Monitor removed from dashboard
- Check monitors table in Supabase
- Monitor should be deleted
- Check activity_events table
- You should see a MONITOR_DELETED event
- The monitor_name_snapshot should preserve the name

### Test 6: Logout and Login

1. Click logout in the top right
2. You should be redirected to login page
3. Login with test@example.com / TestPass123!
4. You should see your dashboard with no monitors (since we deleted it)

### Test 7: User Isolation Test

1. Register a second user:
   - Email: test2@example.com
   - Password: TestPass123!
2. Create a monitor for this user
3. Logout
4. Login as test@example.com
5. You should NOT see test2's monitor

## Step 7: Check Backend Logs

Throughout testing, monitor the backend terminal for:
- Database connection status
- Redis session creation logs
- API request logs
- Any errors or warnings

## Step 8: Test Redis Session Management

1. Login as test@example.com
2. In backend logs, look for:
   - "Created Redis session for user"
3. Check Redis directly (optional):
   ```bash
   docker exec -it uptimewatch-redis redis-cli
   keys uptimewatch:auth:session:v1:*
   ```
4. You should see session keys
5. Logout and check that the session key is deleted

## Troubleshooting

### Database Connection Errors

**Error:** "Connection to database failed"
- Verify SUPABASE_DB_URL is correct
- Check Supabase project is active (not paused)
- Ensure your IP is allowed in Supabase network settings
- Verify password is URL-encoded if it has special characters

**Error:** "Schema uptimewatch does not exist"
- Check Flyway migration logs
- Ensure migrations V1-V5 executed successfully
- Manually check Supabase Table Editor for schema

### Redis Connection Errors

**Error:** "Unable to connect to Redis"
- Verify Docker Desktop is running
- Check `docker-compose ps` shows redis as running
- Verify REDIS_URL is correct
- Try `docker-compose restart redis`

### CORS Errors

**Error:** "CORS policy blocked"
- Verify APP_CORS_ALLOWED_ORIGINS includes your frontend URL
- Check frontend is running on the expected port
- Clear browser cache and cookies

### Migration Failures

**Error:** "Flyway migration failed"
- Check backend logs for specific error
- Verify database permissions
- Try dropping and recreating the schema in Supabase
- Set `spring.flyway.clean-disabled=false` to clean and retry (development only)

## Verification Checklist

Before proceeding to production, verify:

- [ ] Flyway migrations V1-V5 executed successfully
- [ ] All 4 tables created in uptimewatch schema
- [ ] User registration creates record in Supabase
- [ ] Password is BCrypt hashed (not plaintext)
- [ ] Email is normalized to lowercase
- [ ] Monitor creation persists in Supabase
- [ ] Activity events are created automatically
- [ ] Monitor updates persist correctly
- [ ] Monitor deletion works with activity recording
- [ ] User isolation prevents cross-user access
- [ ] Redis sessions are created on login
- [ ] Redis sessions are deleted on logout
- [ ] JWT cookie is HttpOnly
- [ ] Refresh browser preserves data
- [ ] Login from different device works (test if possible)

## Next Steps After Local Testing

Once local testing is successful:

1. Review DEPLOYMENT_GUIDE.md for production deployment
2. Configure Render environment variables
3. Deploy backend to Render
4. Deploy frontend to Vercel
5. Test production deployment
6. Monitor Render logs for any issues
