# UptimeWatch

A web application for monitoring website uptime and performance. React.js frontend with a Spring Boot backend providing JWT authentication.

## Features

- **User Authentication** — Register/login with JWT tokens stored in HttpOnly cookies (secure)
- **Dashboard** — Uptime statistics, stat cards, and recent activity
- **Protected Routes** — Auth-guarded pages with automatic redirect to login
- **Responsive UI** — Built with Tailwind CSS and Lucide icons

## Tech Stack

### Frontend (`/`)
- React 18 + Vite + React Router DOM
- Tailwind CSS, Axios, Lucide React

### Backend (`/backend`)
- Java 23 + Spring Boot 3.3.5 + Spring Security
- JWT (JJWT 0.12.6), BCrypt password hashing, HttpOnly cookie auth
- Currently uses in-memory user storage (Supabase integration planned)

## Prerequisites

- Node.js 18+ and npm
- Java 23+ and Maven 3.6+

## Getting Started

### 1. Frontend

```bash
npm install
cp .env.example .env
npm run dev
```

Runs on `http://localhost:5173` and proxies `/api` to the backend.

### 2. Backend

```powershell
cd backend
# Generate a JWT secret (PowerShell)
[Convert]::ToBase64String((1..32 | ForEach-Object { Get-Random -Minimum 0 -Maximum 256 }))

# Set env vars, then:
mvn spring-boot:run
```

Runs on `http://localhost:8080`.

### Environment Variables

| Variable | Where | Description |
|---|---|---|
| `VITE_API_BASE_URL` | `.env` | API base URL (default `/api` via Vite proxy) |
| `UPTIMEWATCH_JWT_SECRET` | backend env | Base64 JWT signing secret (min 256 bits, required) |
| `APP_CORS_ALLOWED_ORIGINS` | backend env | Allowed frontend origins (default `localhost:3000,3001`) |
| `APP_COOKIE_SECURE` / `APP_COOKIE_SAME_SITE` | backend env | Cookie flags for cross-site HTTPS deployments |

## Project Structure

```
├── src/                  # React frontend
│   ├── components/       # UI components (dashboard, layout, ui)
│   ├── context/          # AuthContext
│   ├── pages/            # Login, Register, Dashboard, etc.
│   └── services/         # API client (Axios)
├── backend/              # Spring Boot backend
│   └── src/main/java/com/uptimewatch/
│       ├── config/       # Security configuration
│       ├── controller/   # REST endpoints (AuthController)
│       ├── security/     # JWT service, cookie resolver, filters
│       ├── service/      # Auth business logic
│       └── repository/   # User storage (in-memory)
└── docs/                 # Phase documentation
```

## Auth API

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Create account |
| POST | `/api/auth/login` | Login (sets HttpOnly cookie) |
| POST | `/api/auth/logout` | Logout (clears cookie, revokes token) |
| GET | `/api/auth/me` | Current user (protected) |

## License

MIT — see [LICENSE](LICENSE).
