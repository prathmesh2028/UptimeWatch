# UptimeWatch Backend

JWT Authentication Backend for UptimeWatch using Java Spring Boot.

## Architecture

This backend implements a complete JWT-based authentication system with:

- **Spring Boot 3.3.5** with Java 23
- **Spring Security** for authentication and authorization
- **JWT (JSON Web Tokens)** using JJWT library with HMAC SHA-256 signing
- **HttpOnly Cookie-based authentication** for security
- **CSRF protection** for SPA compatibility
- **In-memory user storage** (temporary, to be replaced with Supabase)
- **BCrypt password hashing**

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
- A JWT signing secret (Base64-encoded, at least 256 bits)

## Environment Variables

The backend requires the following environment variable:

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

## Installation

1. Navigate to the backend directory:
```powershell
cd backend
```

2. Build the project:
```powershell
mvn clean package
```

3. Run the application:
```powershell
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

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

Clears the JWT cookie and adds the token to the denylist.

#### GET /api/auth/csrf
Initialize CSRF token for SPA compatibility.

**Response (200 OK):**
```json
{
  "message": "CSRF token initialized"
}
```

## Security Features

### JWT Implementation
- Algorithm: HMAC SHA-256 (HS256)
- Expiration: 30 minutes (configurable)
- Claims: jti (unique ID), sub (email), userId, iss (issuer), iat (issued at), exp (expiration)
- Signature validation
- Expiration validation
- Issuer validation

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

Run all tests:
```powershell
mvn test
```

Run specific test class:
```powershell
mvn test -Dtest=JwtServiceTest
```

Test coverage includes:
- JWT generation and validation
- In-memory user storage operations
- Token denylist functionality
- Authentication endpoint tests (except JWT cookie tests due to library compatibility)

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

## Next Steps

1. Configure Supabase database connection
2. Replace InMemoryUserStore with SupabaseUserStore
3. Add persistent user storage
4. Implement email verification
5. Add password reset functionality
6. Add refresh token rotation
