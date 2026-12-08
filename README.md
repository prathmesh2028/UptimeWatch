# UptimeWatch

A modern website monitoring application built with React, Spring Boot, Supabase, and Redis.

## 🚀 Features

- Real-time website monitoring
- User authentication with JWT
- Activity tracking and logging
- Responsive dashboard
- Secure session management with Redis
- PostgreSQL database via Supabase

## 🛠️ Tech Stack

### Frontend
- React 18
- Vite
- Tailwind CSS
- Lucide Icons

### Backend
- Java 23
- Spring Boot 3.3
- Spring Security
- Spring Data JPA
- PostgreSQL (Supabase)
- Redis (Session Management)

### Infrastructure
- Supabase (Database)
- Redis (Sessions)
- Vercel (Frontend hosting)
- Render (Backend hosting)

## 📋 Prerequisites

- Node.js 18+
- Java 23+
- Maven
- Docker & Docker Compose
- Git

## 🏃 Quick Start

### 1. Clone the Repository
```bash
git clone https://github.com/yourusername/uptimewatch.git
cd uptimewatch
```

### 2. Set Up Environment Variables

#### Frontend
```bash
cp .env.example .env
# Edit .env with your local API URL
```

#### Backend
```bash
cd backend
cp .env.example .env
# Edit .env with your Supabase and Redis credentials
```

### 3. Start Redis (Docker)
```bash
docker-compose up -d
```

### 4. Start Backend
```bash
cd backend
./start-backend.sh  # Linux/Mac
# or
.\start-backend.ps1  # Windows
```

### 5. Start Frontend
```bash
npm install
npm run dev
```

### 6. Access the Application
- Frontend: http://localhost:5173
- Backend: http://localhost:8080

## 📦 Deployment

See [DEPLOYMENT_GUIDE.md](./DEPLOYMENT_GUIDE.md) for detailed deployment instructions.

### Quick Deployment Summary

1. **Backend to Render**
   - Follow instructions in `backend/RENDER_ENV.md`
   - Set environment variables in Render dashboard
   - Deploy from GitHub

2. **Redis to Render**
   - Create Redis instance on Render
   - Copy Redis URL to backend environment variables

3. **Frontend to Vercel**
   - Connect GitHub repository to Vercel
   - Set `VITE_API_BASE_URL` environment variable
   - Deploy

## 🔐 Security

- Environment variables are never committed to Git
- JWT secrets are stored in local `.env` files
- Database uses Supabase connection pooling
- Sessions managed securely with Redis
- CORS configured for specific origins

## 📁 Project Structure

```
uptimewatch/
├── backend/                 # Spring Boot backend
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/       # Java source code
│   │   │   └── resources/  # Configuration files
│   │   └── test/           # Test files
│   ├── .env.example        # Environment variables template
│   └── pom.xml             # Maven configuration
├── src/                    # React frontend
│   ├── components/         # React components
│   ├── pages/              # Page components
│   ├── services/           # API services
│   └── utils/              # Utility functions
├── docker-compose.yml      # Redis Docker configuration
├── .env.example           # Frontend environment template
└── README.md              # This file
```

## 🧪 Testing

### Backend Tests
```bash
cd backend
mvn test
```

### Frontend Tests
```bash
npm test
```

## 📝 Environment Variables

### Frontend (.env)
```
VITE_API_BASE_URL=http://localhost:8080/api
```

### Backend (.env)
```
SUPABASE_DB_URL=jdbc:postgresql://...
UPTIMEWATCH_JWT_SECRET=your-secret-here
REDIS_URL=redis://localhost:6379
APP_CORS_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:5173
APP_COOKIE_SECURE=false
APP_COOKIE_SAME_SITE=Lax
PORT=8080
SPRING_PROFILES_ACTIVE=default
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License.

## 🆘 Support

For issues and questions:
- Open an issue on GitHub
- Check the [DEPLOYMENT_GUIDE.md](./DEPLOYMENT_GUIDE.md)
- Review the [DOCKER_SETUP.md](./DOCKER_SETUP.md)

## 🙏 Acknowledgments

- Supabase for the database hosting
- Render for backend hosting
- Vercel for frontend hosting
