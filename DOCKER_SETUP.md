# Local Redis Setup with Docker

This directory contains a Docker Compose configuration for running Redis locally.

## Quick Start

```bash
# Start Redis
docker-compose up -d

# Check Redis is running
docker-compose ps

# View logs
docker-compose logs -f redis

# Stop Redis
docker-compose down
```

## Configuration

- **Image**: redis:7-alpine
- **Port**: 6379
- **Data persistence**: Enabled (volume)
- **Restart policy**: unless-stopped

## Redis Connection URL

```
redis://localhost:6379
```

This is already configured in `backend/.env` for local development.

## Troubleshooting

**Redis not starting:**
```bash
# Check if port 6379 is already in use
netstat -ano | findstr :6379  # Windows
lsof -i :6379  # Linux/Mac

# Kill the process if needed
```

**View Redis data:**
```bash
# Connect to Redis CLI
docker exec -it uptimewatch-redis redis-cli

# List all keys
KEYS *

# Get a specific key
GET your_key_name

# Exit
exit
```

**Reset Redis data:**
```bash
# Stop and remove volume
docker-compose down -v

# Start fresh
docker-compose up -d
```
