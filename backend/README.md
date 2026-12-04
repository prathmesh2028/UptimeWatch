# UptimeWatch Backend

JWT Authentication Backend for UptimeWatch using Java Spring Boot.

## Architecture

This backend implements a complete JWT-based authentication system with:

- **Spring Boot 3.3.5** with Java 23
- **Spring Security** for authentication and authorization
- **JWT (JSON Web Tokens)** using JJWT library with HMAC SHA-256 signing
- **Redis** for centralized JWT session management and revocation
- **HttpOnly Cookie-based authentication** for security
- **CSRF protection** for SPA compatibility
- **In-memory user storage** (temporary, to be replaced with Supabase)
- **BCrypt password hashing**
- **Spring Boot Actuator** for health monitoring

## Project Structure

```
backend/
├── src/
│   ├── main/
│   │   ├── java/com/uptimewatch/
│   │   │   ├── config/              # Security and application configuration
│   │   │   ├── controller/          # REST API endpoints
│   │   │   ├── dto/                 # Data Transfer Objects
│   │   │   ├── entity/              # Domain entities
│   │   │   ├── exception/           # Global exception handling
│   │   │   ├── repository/          # Data access layer (in-memory)
│   │   │   ├── security/            # JWT and authentication logic
│   │   │   └── service/             # Business logic
│   │   └── resources/
│   │       └── application.yml      # Spring configuration
│   └── test/
│       └── java/com/uptimewatch/    # Unit and integration tests
├── pom.xml                          # Maven dependencies
└── README.md                        # This file
```

## Prerequisites

- Java 23 or higher
- Maven 3.6 or higher
- Docker and Docker Compose (for local Redis - Docker Desktop must be running)
- A JWT signing secret (Base64-encoded, at least 256 bits)

## Redis Setup

### Option 1: Local Development with Docker Compose (Recommended)

The backend uses Redis for JWT session management. For local development, use the provided Docker Compose configuration:

**Prerequisites:** Docker Desktop must be running

1. Start Redis:
```powershell
docker compose up -d
```

2. Verify Redis is running:
```powershell
docker compose ps
```

3. Test Redis connectivity:
```powershell
docker exec -it uptimewatch-redis redis-cli ping
```
Expected response: `PONG`

4. Stop Redis:
```powershell
docker compose down
```

5. View Redis logs:
```powershell
docker compose logs redis
```

The Docker Compose configuration includes:
- Redis 7 Alpine image
- Port 6379 exposed on localhost
- Persistent volume for data
- Health check using PING
- Automatic restart unless stopped

### Option 2: Cloud Redis Service (Alternative to Docker)

If Docker Desktop is not available, use a free cloud Redis service:

**Redis Cloud Free Tier:**
1. Sign up at https://redis.com/try-free/
2. Create a free Redis database
3. Get the connection URL (e.g., `redis://host:port` or `rediss://host:port` for TLS)
4. Set the environment variable:
```powershell
$env:REDIS_URL="redis://your-redis-host:port"
```

**Redis Labs Cloud Free:**
1. Sign up at https://cloud.redislabs.com/
2. Create a free database
3. Copy the connection URL from the dashboard
4. Set the environment variable with the provided URL

### Option 3: Development-Only In-Memory Fallback (NOT for Production)

**WARNING: This option is ONLY for immediate development testing when Redis is unavailable. DO NOT use in production.**

To test the application without Redis:
```powershell
# Set profile to use in-memory session storage
$env:SPRING_PROFILES_ACTIVE="dev-no-redis"

# Set JWT secret
$env:UPTIMEWATCH_JWT_SECRET="dGVzdFNlY3JldEtleUZvclRlc3RpbmdQdXJwb3Nlc0FuZFN1Y2g="

# Run application
cd backend
mvn spring-boot:run
```

**Important Notes:**
- Sessions are lost when the application restarts
- No real session revocation across multiple instances
- NOT suitable for production deployment
- Switch to Redis before any production use

### Redis Environment Variable

The backend connects to Redis using the `REDIS_URL` environment variable:

**Local development (default):**
```
REDIS_URL=redis://localhost:6379
```

**Production (Render Key Value):**
```
REDIS_URL=rediss://your-redis-instance.internal.render.com:6379
```

Note the `rediss://` scheme for TLS connections in production.

## Environment Variables

The backend requires the following environment variables:

### UPTIMEWATCH_JWT_SECRET

A Base64-encoded secret key for JWT signing (minimum 256 bits).

**Generate a secure secret using PowerShell:**

```powershell
[Convert]::ToBase64String((1..32 | ForEach-Object { Get-Random -Minimum 0 -Maximum 256 }))
```

**Set the environment variable in PowerShell:**

```powershell
$env:UPTIMEWATCH_JWT_SECRET="your-generated-secret-here"
```

**Set in IDE Run Configuration:**
- Add environment variable: `UPTIMEWATCH_JWT_SECRET=your-generated-secret-here`

### REDIS_URL

Redis connection URL for JWT session management.

**Local development:**
```powershell
$env:REDIS_URL="redis://localhost:6379"
```

**Production (Render):**
Use the internal connection URL provided by Render Key Value service.

### Optional Environment Variables

- `APP_CORS_ALLOWED_ORIGINS`: Comma-separated list of allowed frontend origins (default: `http://localhost:3000,http://localhost:3001`)
- `APP_COOKIE_SECURE`: Set to `true` for production HTTPS (default: `false`)
- `APP_COOKIE_SAME_SITE`: Cookie SameSite policy - `Lax` for same-site, `None` for cross-site (default: `Lax`)
- `PORT`: Server port (default: `8080`)

## Installation

### With Redis (Recommended)

1. Navigate to the backend directory:
```powershell
cd backend
```

2. Start Redis (if using Docker Compose):
```powershell
cd ..
docker compose up -d
cd backend
```

3. Verify Redis connectivity:
```powershell
docker exec -it uptimewatch-redis redis-cli ping
```

4. Set required environment variables:
```powershell
$env:UPTIMEWATCH_JWT_SECRET="your-generated-secret-here"
$env:REDIS_URL="redis://localhost:6379"
```

5. Build the project:
```powershell
mvn clean package
```

6. Run the application:
```powershell
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

### Without Redis (Development Testing Only)

**Use this only for immediate testing when Redis is unavailable. NOT for production.**

1. Navigate to the backend directory:
```powershell
cd backend
```

2. Set required environment variables:
```powershell
$env:UPTIMEWATCH_JWT_SECRET="your-generated-secret-here"
$env:SPRING_PROFILES_ACTIVE="dev-no-redis"
```

3. Build the project:
```powershell
mvn clean package
```

4. Run the application:
```powershell
mvn spring-boot:run
```

The backend will start on `http://localhost:8080` with in-memory session storage.

## API Endpoints

### Authentication Endpoints

#### POST /api/auth/register
Register a new user account.

**Request:**
```json
{
  "fullName": "Test User",
  "email": "test@example.com",
  "password": "StrongPassword@123"
}
```

**Response (201 Created):**
```json
{
  "message": "Account created successfully",
  "user": {
    "id": "uuid-here",
    "fullName": "Test User",
    "email": "test@example.com"
  }
}
```

**Validation Requirements:**
- Full name: minimum 2 characters
- Email: valid email format
- Password: minimum 8 characters, must contain uppercase, lowercase, number, and special character

#### POST /api/auth/login
Authenticate a user and receive JWT cookie.

**Request:**
```json
{
  "email": "test@example.com",
  "password": "StrongPassword@123"
}
```

**Response (200 OK):**
```json
{
  "message": "Login successful",
  "user": {
    "id": "uuid-here",
    "fullName": "Test User",
    "email": "test@example.com"
  }
}
```

The JWT token is set in an HttpOnly cookie named `UPTIMEWATCH_ACCESS_TOKEN`.

#### GET /api/auth/me
Get the currently authenticated user.

**Response (200 OK):**
```json
{
  "authenticated": true,
  "user": {
    "id": "uuid-here",
    "fullName": "Test User",
    "email": "test@example.com"
  }
}
```

Requires valid JWT cookie.

#### POST /api/auth/logout
Logout and revoke the current JWT token.

**Response (200 OK):**
```json
{
  "message": "Logout successful"
}
```

Clears the JWT cookie and deletes the corresponding Redis session. The JWT becomes immediately invalid even if the cookie is restored.

#### GET /api/auth/csrf
Initialize CSRF token for SPA compatibility.

**Response (200 OK):**
```json
{
  "message": "CSRF token initialized"
}
```

## Security Features

### Redis Session Management
- **Active Session Allowlist**: Only JWTs with corresponding Redis sessions are accepted
- **Session Metadata**: Stores jti, userId, email, fullName, issuedAt, expiresAt, status
- **Automatic Expiration**: Redis TTL matches JWT expiration
- **Immediate Revocation**: Logout deletes Redis session, invalidating JWT immediately
- **Multiple Sessions**: Each login creates a unique session with independent jti
- **Fail-Closed**: Redis unavailability returns 503, never falls back to in-memory
- **Key Structure**: `uptimewatch:auth:session:v1:{jti}`

### JWT Implementation
- Algorithm: HMAC SHA-256 (HS256)
- Expiration: 30 minutes (configurable)
- Claims: jti (unique ID), sub (email), userId, iss (issuer), iat (issued at), exp (expiration)
- Signature validation
- Expiration validation
- Issuer validation
- Redis session validation on every protected request

### Cookie Security
- HttpOnly: true (prevents JavaScript access)
- Secure: false for local HTTP development (set to true for production with HTTPS)
- SameSite: Lax
- Path: /
- Max-Age: 30 minutes

### CSRF Protection
- CookieCsrfTokenRepository with HttpOnly false
- CSRF token exposed via X-CSRF-TOKEN header
- Exempt endpoints: /api/auth/register, /api/auth/login, /api/auth/logout
- Compatible with Axios withXSRFToken configuration

### CORS Configuration
- Allowed origins: http://localhost:3000 (configurable)
- Allowed methods: GET, POST, PUT, PATCH, DELETE, OPTIONS
- Allowed headers: Content-Type, X-XSRF-TOKEN, Authorization
- Credentials: enabled
- Preflight cache: 1 hour

## Password Security
- BCrypt hashing with default rounds
- Never store plaintext passwords
- Never return password hashes in API responses

## Temporary Storage Limitations

**IMPORTANT:** This implementation uses in-memory storage for development purposes only.

**Current limitations:**
- Users are lost when the backend restarts
- No persistent storage
- Thread-safe but not scalable
- Intended for development and testing only

**Future implementation:**
- Supabase database integration
- Persistent user accounts
- Replace InMemoryUserStore with Supabase-backed implementation
- UserStore abstraction makes this replacement straightforward

## Testing

### Automated Tests

Run all tests:
```powershell
mvn test
```

Run specific test class:
```powershell
mvn test -Dtest=JwtServiceTest
mvn test -Dtest=RedisJwtSessionStoreIntegrationTest
mvn test -Dtest=RedisAuthIntegrationTest
```

Test coverage includes:
- JWT generation and validation
- Redis session creation and retrieval
- Redis session expiration and TTL
- Session validation and revocation
- Multi-session independence
- Authentication endpoint integration tests with Testcontainers Redis

**Note:** Integration tests use Testcontainers to spin up a disposable Redis instance for testing.

### Manual API Testing with Postman

A complete Postman collection is provided for manual API testing:

**Import the collection:**
1. Open Postman
2. Click "Import" and select `UptimeWatch-API-Tests.postman.json`
3. Set environment variable `baseUrl` to `http://localhost:8080`
4. Run the collection or individual requests

**The collection includes:**
- Register User (creates Redis session)
- Login User (creates new session)
- Get Current User (validates JWT + Redis session)
- Get CSRF Token
- Logout (deletes Redis session)
- Redis Health Check
- Test Reuse Revoked JWT

**For detailed testing guide:** See `UptimeWatch-API-Testing-Guide.md` in the project root.

### Quick Start Testing Script

Run the automated setup and testing script:

```powershell
# From project root
.\test-redis-setup.ps1
```

This script will:
- Start Redis with Docker Compose
- Set environment variables
- Start the Spring Boot backend
- Provide next steps for Postman testing

### Manual PowerShell Testing

Run the manual API testing script:

```powershell
# From project root
.\manual-api-test.ps1
```

This script tests:
- User registration
- User login
- CSRF token retrieval
- Redis health check
- Session details in Redis

## Health Monitoring

The backend exposes health endpoints via Spring Boot Actuator:

### Redis Health Check

Check Redis connectivity:
```powershell
curl http://localhost:8080/actuator/health
```

**Response (Redis healthy):**
```json
{
  "status": "UP",
  "components": {
    "redis": {
      "status": "UP",
      "details": {
        "redis": "Connected"
      }
    }
  }
}
```

**Response (Redis unhealthy):**
```json
{
  "status": "DOWN",
  "components": {
    "redis": {
      "status": "DOWN",
      "details": {
        "redis": "Connection failed"
      }
    }
  }
}
```

### Readiness Probe

Check application readiness:
```powershell
curl http://localhost:8080/actuator/health/readiness
```

Health endpoints are restricted to authorized access in production.

## Development Notes

### JWT Library Compatibility
The implementation uses JJWT for token generation and Spring Security's Nimbus for validation. Due to library compatibility, some integration tests that rely on cookie-based JWT authentication are disabled. Manual testing with actual HTTP requests is recommended for full verification.

### Running Tests Manually
1. Generate JWT secret
2. Set environment variable
3. Run `mvn test`
4. Verify all non-disabled tests pass

## Build Commands

```powershell
# Clean and compile
mvn clean compile

# Run tests
mvn test

# Package (skip tests)
mvn package -DskipTests

# Run application
mvn spring-boot:run

# Run with custom port
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=9090
```

## Frontend Integration

The frontend is configured to communicate with this backend:
- Base URL: `http://localhost:8080/api`
- Axios with `withCredentials: true`
- Axios with `withXSRFToken: true`
- CSRF token handled automatically
- JWT handled via HttpOnly cookies

## Troubleshooting

### Application fails to start
- Ensure `UPTIMEWATCH_JWT_SECRET` environment variable is set
- Verify the secret is valid Base64 and at least 32 bytes when decoded
- Check Java version is 23 or higher
- Ensure Redis is running (`docker compose ps`)
- Verify `REDIS_URL` environment variable is set correctly

### Redis connection errors
- Verify Redis is running: `docker compose ps`
- Test Redis connectivity: `docker exec -it uptimewatch-redis redis-cli ping`
- Check REDIS_URL format: `redis://localhost:6379` for local, `rediss://...` for TLS
- Verify Redis port 6379 is not blocked by firewall
- Check Redis logs: `docker compose logs redis`

### Login returns 503 Service Unavailable
- Redis is likely unavailable or connection failed
- Check Redis health: `curl http://localhost:8080/actuator/health`
- Verify Redis is running and accessible
- Check application logs for Redis connection errors

### Authenticated requests return 401
- Verify JWT cookie is present and valid
- Check Redis session exists for the JWT's jti
- Verify session has not expired
- Check session status is ACTIVE
- Review Redis keys: `docker exec -it uptimewatch-redis redis-cli keys "uptimewatch:*"`

### JWT validation fails
- Verify the same secret is used for signing and validation
- Check token expiration (30 minutes)
- Ensure issuer matches: "uptimewatch-api"

### CORS errors
- Verify frontend origin matches CORS configuration
- Check that credentials are enabled in both backend and frontend
- Ensure cookies are being sent with requests

### CSRF errors
- Call GET /api/auth/csrf before state-changing requests
- Verify X-XSRF-TOKEN header is being sent
- Check CSRF token is not being modified

## Production Deployment (Render)

### Render Key Value Setup

1. **Create a Redis instance:**
   - Go to Render Dashboard
   - Create new "Key Value" (Redis) instance
   - Choose same region as your backend service
   - Enable persistence if available

2. **Configure internal connection:**
   - Use the internal connection URL for best performance
   - Format: `rediss://your-instance.internal.render.com:6379`
   - Copy the connection URL

3. **Deploy backend service:**
   - Create new Web Service on Render
   - Connect your Git repository
   - Set build command: `mvn clean package`
   - Set start command: `java -jar target/uptimewatch-backend-1.0.0.jar`

4. **Set environment variables:**
   ```
   UPTIMEWATCH_JWT_SECRET=your-production-secret
   REDIS_URL=rediss://your-instance.internal.render.com:6379
   APP_CORS_ALLOWED_ORIGINS=https://your-frontend-domain.vercel.app
   APP_COOKIE_SECURE=true
   APP_COOKIE_SAME_SITE=None
   SPRING_PROFILES_ACTIVE=prod
   ```

5. **Cross-site cookie considerations:**
   - If frontend (Vercel) and backend (Render) are on different domains:
     - Set `APP_COOKIE_SECURE=true`
     - Set `APP_COOKIE_SAME_SITE=None`
     - Ensure HTTPS is enabled on both
   - If using custom domains under the same registrable domain:
     - Set `APP_COOKIE_SECURE=true`
     - Set `APP_COOKIE_SAME_SITE=Lax`
     - Configure exact CORS origins

6. **Verify deployment:**
   - Check Render logs for startup errors
   - Test health endpoint: `https://your-backend.onrender.com/actuator/health`
   - Verify Redis connectivity in health check
   - Test authentication flow end-to-end

### Redis Outage Handling

The application implements fail-closed behavior:
- **503 Service Unavailable**: Redis temporarily unavailable
- **401 Unauthorized**: Invalid credentials or missing session
- Frontend should distinguish between 503 (temporary) and 401 (auth invalid)
- Do not automatically redirect to login on 503

## Next Steps

1. Configure Supabase database connection
2. Replace InMemoryUserStore with SupabaseUserStore
3. Add persistent user storage (Redis remains for session management only)
4. Implement email verification
5. Add password reset functionality
6. Add refresh token rotation (optional)
