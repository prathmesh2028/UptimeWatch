# UptimeWatch

A modern web application for monitoring website uptime and performance. Built with React.js and Tailwind CSS, designed to integrate with a Spring Boot backend for robust authentication and data management.

## 🚀 Features

- **Real-time Monitoring** - Track website uptime 24/7
- **User Authentication** - Secure login and registration (prepared for Spring Boot JWT)
- **Dashboard** - Comprehensive uptime statistics and performance metrics
- **Responsive Design** - Beautiful UI built with Tailwind CSS
- **Modern Architecture** - Strict separation of frontend and backend responsibilities

## 🛠️ Tech Stack

### Frontend
- **React.js** 18.3.1 - UI framework
- **Tailwind CSS** 3.4.14 - Styling
- **React Router DOM** 6.26.2 - Client-side routing
- **Axios** 1.7.7 - HTTP client
- **Lucide React** 0.451.0 - Icon library
- **Vite** 5.4.10 - Build tool

### Backend (To Be Implemented)
- Java Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- MySQL
- JWT (HttpOnly cookies)

## 📋 Prerequisites

- Node.js 18+ and npm
- Git

## 🚦 Phase 1 Status: ✅ Complete

**Frontend architecture audit and backend separation completed.**

The frontend is now a pure React.js + Tailwind CSS application with:
- ✅ Strict separation of frontend and backend responsibilities
- ✅ No backend business logic in JavaScript
- ✅ Prepared for Spring Boot cookie-based JWT authentication
- ✅ Security improvements (removed localStorage token storage)
- ✅ Centralized API communication via Axios
- ✅ Build compiles successfully

**See [docs/phase-1.md](docs/phase-1.md) for complete audit report and integration requirements.**

## 📦 Installation

1. Clone the repository:
```bash
git clone https://github.com/prathmesh2028/UptimeWatch.git
cd UptimeWatch
```

2. Install dependencies:
```bash
npm install
```

3. Set up environment variables:
```bash
cp .env.example .env
```

4. Configure your API base URL in `.env`:
```env
VITE_API_BASE_URL=http://localhost:8080/api
```

## 🏃 Running the Application

### Development Server
```bash
npm run dev
```
The application will be available at `http://localhost:3000`

### Production Build
```bash
npm run build
```
Build output will be in the `dist/` directory.

### Preview Production Build
```bash
npm run preview
```

## 📁 Project Structure

```
UptimeWatch/
├── docs/
│   └── phase-1.md                    # Phase 1 audit report
├── src/
│   ├── components/
│   │   ├── layout/
│   │   │   └── ProtectedRoute.jsx   # Route protection (navigation only)
│   │   └── ui/                       # Reusable UI components
│   ├── context/
│   │   ├── AuthContext.jsx          # Authentication state management
│   │   └── ToastContext.jsx         # Toast notification state
│   ├── pages/
│   │   ├── Dashboard.jsx             # Main dashboard
│   │   ├── ForgotPassword.jsx       # Password reset
│   │   ├── Login.jsx                # Login page
│   │   ├── NotFound.jsx             # 404 page
│   │   └── Register.jsx             # Registration page
│   ├── services/
│   │   ├── api.js                   # Axios configuration
│   │   └── authService.js           # Authentication API calls
│   ├── utils/
│   │   └── validation.js            # Client-side validation
│   ├── App.jsx                      # Main app with routing
│   ├── main.jsx                     # React entry point
│   └── index.css                    # Global styles
├── .env.example                     # Environment variables template
├── .gitignore                       # Git ignore rules
├── index.html                       # HTML entry point
├── package.json                     # Dependencies
├── vite.config.js                   # Vite configuration
├── tailwind.config.js               # Tailwind configuration
└── postcss.config.js                # PostCSS configuration
```

## 🔐 Authentication Architecture

### Current State (Frontend-Only)
The frontend maintains:
- UI authentication state (`isAuthenticated`, `user`, `isLoading`)
- Form validation and user feedback
- API request initiation
- Navigation control via ProtectedRoute

**⚠️ Important:** This is NOT actual authentication. It is frontend state management only.

### Prepared State (Cookie-Based JWT)
The frontend is prepared for:
- Spring Boot JWT generation and validation
- HttpOnly, Secure cookie token storage
- Backend-managed session lifecycle
- Spring Security authorization enforcement

### What Frontend Does NOT Do
- ❌ JWT generation or validation
- ❌ Password hashing
- ❌ Credential verification
- ❌ Authorization decisions
- ❌ Session management

### What Frontend DOES Do
- ✅ UI state management
- ✅ Form validation (UX only)
- ✅ API request initiation
- ✅ Display backend responses
- ✅ Navigation control (not authorization)

## 🔌 Backend Integration Requirements

### Required Endpoints
- `POST /api/auth/login` - User login
- `POST /api/auth/register` - User registration
- `POST /api/auth/logout` - User logout
- `GET /api/auth/me` - Get current user
- `POST /api/auth/forgot-password` - Request password reset
- `POST /api/auth/reset-password` - Reset password

### Spring Security Configuration
- CORS with credentials enabled
- JWT generation and validation
- HttpOnly, Secure cookies
- Stateless session management

### Database Requirements
- User entity with Spring Data JPA
- BCrypt password hashing
- User repository with Hibernate

**See [docs/phase-1.md](docs/phase-1.md) for detailed integration requirements.**

## ⚠️ Production Readiness

**The frontend is NOT production-ready without backend integration.**

Required before production:
- ✅ Spring Boot backend with JWT authentication
- ✅ Spring Security configuration
- ✅ Database setup with user management
- ✅ CORS configuration for cookie support
- ✅ All business logic implemented in Java
- ✅ HTTPS enabled (required for Secure cookies)
- ✅ Comprehensive security testing

## 🚧 Next Steps (Phase 2)

1. Set up Spring Boot project with required dependencies
2. Configure Spring Security for JWT authentication
3. Implement JWT generation and validation
4. Create user entity and repository
5. Implement authentication endpoints
6. Configure CORS for cookie support
7. Set up database with MySQL
8. Implement password hashing with BCrypt
9. Add email service for password reset
10. Integrate and test full authentication flow

## 📄 License

ISC

## 👥 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## 📧 Support

For support, please open an issue on GitHub.

---

**Phase 1 Complete | December 2, 2026**
