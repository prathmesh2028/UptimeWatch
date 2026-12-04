# UptimeWatch API Testing Guide

## Prerequisites

1. Start Redis:
```powershell
cd C:\IT\Projects\UptimeWatch
docker compose up -d
```

2. Verify Redis is running:
```powershell
docker compose ps
```

3. Start Backend:
```powershell
cd C:\IT\Projects\UptimeWatch\backend
$env:UPTIMEWATCH_JWT_SECRET="dGVzdFNlY3JldEtleUZvclRlc3RpbmdQdXJwb3Nlc0FuZFN1Y2g="
$env:REDIS_URL="redis://localhost:6379"
mvn spring-boot:run
```

4. Backend will start on: `http://localhost:8080`

## Test Data

Use this test user for all tests:
```json
{
  "fullName": "Test User",
  "email": "testuser@example.com",
  "password": "TestPass@123"
}
```

## API Endpoints to Test

### 1. POST /api/auth/register
**Purpose:** Register a new user and create Redis session

**Request:**
```http
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "fullName": "Test User",
  "email": "testuser@example.com",
  "password": "TestPass@123"
}
```

**Expected Response (201 Created):**
```json
{
  "message": "Account created successfully",
  "user": {
    "id": "uuid-here",
    "fullName": "Test User",
    "email": "testuser@example.com"
  }
}
```

**Verification Steps:**
1. Check response status is 201
2. Check Set-Cookie header contains `UPTIMEWATCH_ACCESS_TOKEN`
3. Verify Redis session created:
```powershell
docker exec uptimewatch-redis redis-cli keys "uptimewatch:*"
```
4. Check session TTL:
```powershell
docker exec uptimewatch-redis redis-cli TTL "uptimewatch:auth:session:v1:{jti}"
```
5. View session data:
```powershell
docker exec uptimewatch-redis redis-cli GET "uptimewatch:auth:session:v1:{jti}"
```

---

### 2. POST /api/auth/login
**Purpose:** Authenticate user and create new Redis session

**Request:**
```http
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "email": "testuser@example.com",
  "password": "TestPass@123"
}
```

**Expected Response (200 OK):**
```json
{
  "message": "Login successful",
  "user": {
    "id": "uuid-here",
    "fullName": "Test User",
    "email": "testuser@example.com"
  }
}
```

**Verification Steps:**
1. Check response status is 200
2. Check Set-Cookie header contains new `UPTIMEWATCH_ACCESS_TOKEN`
3. Verify new Redis session created with different jti
4. Check that previous session still exists (multi-session support)
5. Verify session data matches user

---

### 3. GET /api/auth/me
**Purpose:** Get current authenticated user (validates JWT + Redis session)

**Request:**
```http
GET http://localhost:8080/api/auth/me
Cookie: UPTIMEWATCH_ACCESS_TOKEN={your-jwt-token}
```

**Expected Response (200 OK):**
```json
{
  "authenticated": true,
  "user": {
    "id": "uuid-here",
    "fullName": "Test User",
    "email": "testuser@example.com"
  }
}
```

**Verification Steps:**
1. Check response status is 200
2. Verify user data matches authenticated user
3. Check backend logs for "Redis session validated" message
4. JWT signature is validated
5. Redis session exists and is active

---

### 4. GET /api/auth/csrf
**Purpose:** Initialize CSRF token for SPA

**Request:**
```http
GET http://localhost:8080/api/auth/csrf
```

**Expected Response (200 OK):**
```json
{
  "message": "CSRF token initialized"
}
```

**Verification Steps:**
1. Check response status is 200
2. Check Set-Cookie header contains XSRF-TOKEN
3. Check response header contains X-CSRF-TOKEN

---

### 5. POST /api/auth/logout
**Purpose:** Logout and delete Redis session

**Request:**
```http
POST http://localhost:8080/api/auth/logout
Cookie: UPTIMEWATCH_ACCESS_TOKEN={your-jwt-token}
```

**Expected Response (200 OK):**
```json
{
  "message": "Logout successful"
}
```

**Verification Steps:**
1. Check response status is 200
2. Check Set-Cookie header clears JWT cookie (Max-Age=0)
3. Verify Redis session deleted:
```powershell
docker exec uptimewatch-redis redis-cli keys "uptimewatch:*"
```
4. Try to reuse the JWT with /api/auth/me - should return 401

---

## Redis Verification Commands

### View all sessions:
```powershell
docker exec uptimewatch-redis redis-cli keys "uptimewatch:*"
```

### View specific session:
```powershell
docker exec uptimewatch-redis redis-cli GET "uptimewatch:auth:session:v1:{jti}"
```

### Check session TTL:
```powershell
docker exec uptimewatch-redis redis-cli TTL "uptimewatch:auth:session:v1:{jti}"
```

### Delete specific session (manual):
```powershell
docker exec uptimewatch-redis redis-cli DEL "uptimewatch:auth:session:v1:{jti}"
```

### Flush all sessions (reset):
```powershell
docker exec uptimewatch-redis redis-cli FLUSHDB
```

## JWT Verification

### Decode JWT (use jwt.io or Postman):
1. Copy JWT from cookie
2. Paste at https://jwt.io
3. Verify claims:
   - `sub`: user email
   - `userId`: user UUID
   - `jti`: unique token ID
   - `iss`: "uptimewatch-api"
   - `exp`: expiration timestamp
   - `iat`: issued at timestamp

### Manual JWT validation:
```powershell
# Extract jti from JWT (first part after last dot)
# Use this jti to verify Redis session exists
```

## Test Scenarios

### Scenario 1: Valid JWT + Valid Redis Session
1. Register user
2. Call /api/auth/me with JWT cookie
3. **Expected:** 200 OK with user data

### Scenario 2: Valid JWT + Missing Redis Session
1. Register user
2. Manually delete Redis session
3. Call /api/auth/me with JWT cookie
4. **Expected:** 401 Unauthorized

### Scenario 3: Expired JWT
1. Register user
2. Wait 30+ minutes
3. Call /api/auth/me with JWT cookie
4. **Expected:** 401 Unauthorized

### Scenario 4: Tampered JWT
1. Register user
2. Modify JWT (change one character)
3. Call /api/auth/me with modified JWT
4. **Expected:** 401 Unauthorized

### Scenario 5: Logout + Reuse JWT
1. Register user
2. Logout
3. Call /api/auth/me with old JWT
4. **Expected:** 401 Unauthorized

### Scenario 6: Multiple Independent Sessions
1. Register user
2. Login again (new session)
3. Check Redis - should have 2 sessions
4. Logout from one session
5. Check Redis - should have 1 session remaining
6. Other session should still work

### Scenario 7: Redis Unavailable
1. Stop Redis: `docker compose down`
2. Try to register/login
3. **Expected:** 503 Service Unavailable
4. Restart Redis: `docker compose up -d`

## Health Check

### Check Redis health:
```http
GET http://localhost:8080/api/health/redis
```

**Expected Response (200 OK):**
```json
{
  "status": "UP",
  "redis": "Connected"
}
```

## Common Issues

### 401 Unauthorized
- JWT cookie missing
- JWT signature invalid
- JWT expired
- Redis session missing
- Redis session expired
- Session status not ACTIVE

### 503 Service Unavailable
- Redis not running
- Redis connection failed
- REDIS_URL not set correctly

### 409 Conflict
- Email already registered
- Try with different email

## Postman Setup

See the exported Postman collection in `UptimeWatch-API-Tests.postman.json`

Import the collection into Postman and run:
1. Individual requests
2. Entire collection with Collection Runner
3. Set up environment variables for:
   - `baseUrl`: http://localhost:8080
   - `jwtToken`: (auto-extracted from responses)
