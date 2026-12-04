# Phase 3: Authentication Session Management Fix

## Issues Fixed

### 1. Malformed URL Error
- **Problem**: Postman requests failed with "malformed URL" due to `%0A` (newline character) at end of URL
- **Solution**: Remove trailing newline from Postman request URLs

### 2. Redis Session Deserialization
- **Problem**: Sessions stored in Redis couldn't be retrieved, causing "Session not found" errors
- **Root Causes**:
  - Redis returned `LinkedHashMap` instead of `JwtSession` objects (missing type info)
  - JSON had `active` field not present in `JwtSession` class
- **Solutions**:
  - Modified `RedisJwtSessionStore.java` to handle `LinkedHashMap` deserialization using `ObjectMapper.convertValue`
  - Added `@JsonIgnoreProperties(ignoreUnknown = true)` to `JwtSession.java`

## Files Modified

- `backend/src/main/java/com/uptimewatch/session/RedisJwtSessionStore.java`
- `backend/src/main/java/com/uptimewatch/session/JwtSession.java`

## Authentication Flow (Now Working)

1. **POST /api/auth/login** → Creates session in Redis, sets JWT cookie
2. **GET /api/auth/me** → Validates session from Redis using cookie
3. **POST /api/auth/logout** → Deletes session from Redis, clears cookie

## Postman Configuration

To test in Postman:
- Enable Cookie Manager (Settings → Cookies → "Keep cookies when sending requests")
- Or manually add `Cookie: UPTIMEWATCH_ACCESS_TOKEN=<token>` header

## Production Readiness

- Backend is production-ready for Render deployment
- Render Redis works identically to local Redis
- `RedisConfig.java` handles both `redis://` (local) and `rediss://` (production TLS)
- Required env vars for Render: `REDIS_URL`, `UPTIMEWATCH_JWT_SECRET`, `APP_COOKIE_SECURE=true`, `APP_COOKIE_SAME_SITE=None`
