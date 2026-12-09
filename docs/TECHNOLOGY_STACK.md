# Technology Stack

## Frontend

| Technology | What is it? | Why use it? | Where used? |
|------------|-------------|-------------|------------|
| **React.js** | UI component library | Component reusability, virtual DOM, large ecosystem | All React components in `src/` |
| **Vite** | Frontend build tool | Fast HMR, native ES modules, optimized builds | Build tool, dev server |
| **Tailwind CSS** | Utility-first CSS | No custom CSS, responsive design, small bundle | Component styling |
| **Axios** | HTTP client | Cookie support, CSRF tokens, error handling | API calls in `src/services/` |
| **React Router** | Client-side routing | URL-based navigation, protected routes | App.jsx routing |

## Backend

| Technology | What is it? | Why use it? | Where used? |
|------------|-------------|-------------|------------|
| **Java 23** | Programming language | Strong typing, Spring Boot support | All backend Java code |
| **Spring Boot** | Application framework | Rapid development, auto-configuration, embedded Tomcat | UptimeWatchApplication.java |
| **Spring Security** | Security framework | JWT validation, CSRF protection, filter chain | SecurityConfig.java |
| **Spring Data JPA** | Database access | Repository pattern, automatic queries | All repository interfaces |
| **Hibernate** | ORM implementation | Maps entities to tables, schema validation | JPA entity classes |
| **BCrypt** | Password hashing | Slow hashing, salt management, industry standard | PasswordEncoderConfig.java |
| **JWT** | Token format | Stateless auth, self-contained, scales | JwtService.java |
| **Flyway** | Database migrations | Versioned schema changes, automatic execution | Migration files in db/migration/ |

## Database

| Technology | What is it? | Why use it? | Where used? |
|------------|-------------|-------------|------------|
| **Supabase** | Managed PostgreSQL | No self-hosting, automatic backups, connection pooling | All persistent data |
| **PostgreSQL** | Relational database | ACID compliance, advanced indexes, TIMESTAMPTZ | Supabase foundation |
| **UUID** | Unique identifier | Globally unique, no sequential gaps | All primary keys |
| **Redis** | Key-value store | Fast in-memory access, TTL for expiration | JWT session storage |
| **JDBC** | Database API | Standard Java database connectivity | HikariCP connection pool |
| **HikariCP** | Connection pool | Fast, lightweight, reliable connection management | application.yml |

## Infrastructure

| Technology | What is it? | Why use it? | Where used? |
|------------|-------------|-------------|------------|
| **Docker** | Container platform | Consistent environments, easy Redis setup | Redis container locally |
| **Render** | Cloud platform | Easy deployment, background worker support | Backend API and worker |
| **Vercel** | Frontend hosting | Automatic deployments, edge network, React support | React frontend |
| **Git** | Version control | Source management, deployment trigger | GitHub repository |

## Monitoring Concepts

| Concept | What is it? | Why use it? |
|---------|-------------|-------------|
| **Uptime** | Percentage of time system is operational | Measure reliability, track SLAs |
| **Downtime** | Period when system is unavailable | Measure impact, calculate duration |
| **HTTP Health Check** | Request to verify availability | Detect issues, measure performance |
| **Response Time** | Request duration | Identify performance degradation |
| **Incident** | Recorded downtime period | Track history, analyze trends |
| **SSRF** | Server-Side Request Forgery attack | Prevent internal infrastructure access |
| **DNS Rebinding** | DNS resolution change attack | Prevent IP bypass |
| **State Machine** | State transition logic | Deterministic behavior, incident management |

## Technical Terms

| Term | Meaning |
|------|---------|
| **Stateless** | No server-side session storage, JWT self-contained |
| **Idempotent** | Multiple identical requests have same effect |
| **TTL** | Time To Live - automatic expiration |
| **SKIP LOCKED** | PostgreSQL row locking that skips locked rows |
| **HttpOnly** | Cookie not accessible to JavaScript (XSS protection) |
| **SameSite** | Cookie attribute for cross-site request control |
| **CORS** | Cross-Origin Resource Sharing - controls cross-origin requests |
| **CSRF** | Cross-Site Request Forgery - prevents unauthorized state changes |
| **Connection Pool** | Cache of database connections for reuse |
| **ORM** | Object-Relational Mapping - maps objects to database tables |

---

For implementation details, see specific topic documents.
