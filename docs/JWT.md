# JWT Authentication in UptimeWatch

## What is JWT?

JSON Web Token is a compact, URL-safe token that represents claims between two parties. It's signed, not encrypted, and self-contained.

### Why JWT?

**Without JWT**: Verify password on every request (expensive), maintain server sessions (memory intensive)

**With JWT**: Sign token once, client presents it, verify signature (scales easily)

## JWT Structure

```
HEADER.PAYLOAD.SIGNATURE
```

**Header**: Algorithm (HS256) and type (JWT)

**Payload**: Claims (jti, sub, userId, iss, iat, exp)

**Signature**: HMAC SHA-256 with secret key

**Claims Explained**:
- `jti`: Unique token ID for revocation
- `sub`: User email
- `userId`: User UUID
- `iss`: "uptimewatch-api"
- `iat`: Issued timestamp
- `exp`: Expiration timestamp (30 minutes)

## JWT in UptimeWatch

**Generation**: `JwtService.generateToken()` creates token with claims

**Validation**: `JwtService.validateToken()` checks signature and expiration

**Secret**: `UPTIMEWATCH_JWT_SECRET` environment variable (Base64-encoded, min 256 bits)

**Actual Implementation**: `backend/src/main/java/com/uptimewatch/security/JwtService.java`

## Redis Session Management

**Why Redis?** JWT alone cannot be revoked before expiration. Redis provides immediate revocation.

**Session Key**: `uptimewatch:auth:session:v1:{jti}`

**TTL**: 30 minutes (matches JWT expiration)

**Value**: JSON with userId, email, createdAt

**Implementation**: `backend/src/main/java/com/uptimewatch/session/RedisJwtSessionStore.java`

### Session Flow

```mermaid
sequenceDiagram
    API->>Redis: SET session:{jti} value TTL 1800
    API-->>API: OK
    API->>Redis: GET session:{jti}
    Redis-->>API: Session data
    API->>Redis: DELETE session:{jti}
    Redis-->>API: OK
```

## HttpOnly Cookies

**Why HttpOnly?** Prevents XSS attacks - JavaScript cannot read the cookie

**Secure Flag**: false (local HTTP), true (production HTTPS)

**SameSite**: Lax (local), None (production cross-domain)

**Cookie Name**: `UPTIMEWATCH_ACCESS_TOKEN`

**Implementation**: `JwtService.createJwtCookie()`

## CORS vs CSRF

**CORS** (Cross-Origin Resource Sharing): Controls which origins can make requests. Configured in `SecurityConfig.java` with specific allowed origins.

**CSRF** (Cross-Site Request Forgery): Prevents unauthorized state-changing requests. Uses `CookieCsrfTokenRepository` with XSRF-TOKEN cookie.

**Key Difference**: CORS restricts who can request, CSRF prevents malicious requests from authenticated users.

## Authentication Sequence

```mermaid
sequenceDiagram
    User->>React: Login
    React->>API: POST /api/auth/login
    API->>Supabase: Find user
    API->>API: Verify password (BCrypt)
    API->>API: Generate JWT
    API->>Redis: Store session
    API-->>React: JWT cookie
    React->>API: GET /api/dashboard
    API->>API: Validate JWT
    API->>Redis: Check session
    API-->>React: Data
```

## Important Files

| File | Responsibility |
|------|---------------|
| `JwtService.java` | Token generation, signing, validation |
| `CookieBearerTokenResolver.java` | Extract JWT from cookie |
| `JwtSessionValidationFilter.java` | Validate JWT and Redis session |
| `RedisJwtSessionStore.java` | Redis session CRUD |
| `SecurityConfig.java` | Spring Security, CORS, CSRF |
| `AuthService.java` | Authentication business logic |
| `AuthController.java` | Authentication endpoints |

## Interview Explanation

*"UptimeWatch uses JWT with Redis for authentication. When a user logs in, the server verifies credentials against Supabase using BCrypt, generates a JWT signed with HMAC SHA-256, and stores the session in Redis with a 30-minute TTL. The JWT is set as an HttpOnly cookie to prevent XSS attacks. For subsequent requests, the server validates the JWT signature and checks Redis to ensure the session is still active. This allows immediate token revocation by deleting the session from Redis, while the self-contained JWT provides stateless authentication that scales horizontally."*

---

For Redis vs Supabase responsibilities, see [DATABASE_AND_DATA_MODEL.md](./DATABASE_AND_DATA_MODEL.md)
