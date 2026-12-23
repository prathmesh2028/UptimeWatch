# Quick Start - UptimeWatch Backend on Kubernetes

This is a condensed version of the complete guide. For detailed instructions, see [FROM_SCRATCH_GUIDE.md](FROM_SCRATCH_GUIDE.md).

---

## Prerequisites

- Git, Docker, kubectl installed
- Kubernetes cluster running (Minikube, Kind, or cloud)
- Supabase account
- Redis account (Redis Cloud or Upstash)

---

## 1. Clone Repository

```bash
git clone https://github.com/prathmesh2028/UptimeWatch.git
cd UptimeWatch
```

---

## 2. Set Up External Services

### Supabase
1. Create project at https://supabase.com
2. Get connection string from Settings → Database
3. Convert to JDBC format:
   ```
   jdbc:postgresql://[host]:[port]/postgres?user=postgres&password=[password]
   ```

### Redis
1. Create database at https://redis.com or https://upstash.com
2. Get connection string:
   ```
   redis://default:[password]@[host]:[port]
   ```

---

## 3. Build Docker Image

```bash
cd backend
docker build -t uptimewatch-backend:latest .

# For Minikube:
minikube image load uptimewatch-backend:latest

# For Kind:
kind load docker-image uptimewatch-backend:latest --name kind

# For cloud (push to registry):
docker tag uptimewatch-backend:latest your-registry/uptimewatch-backend:latest
docker push your-registry/uptimewatch-backend:latest
```

---

## 4. Update Configuration

Edit `k8s/configmap.yaml`:
```yaml
APP_CORS_ALLOWED_ORIGINS: "http://localhost:5173,https://your-frontend-domain.com"
APP_COOKIE_SECURE: "false"  # Set to true for HTTPS
APP_COOKIE_SAME_SITE: "Lax"
```

Edit `k8s/backend-deployment.yaml` (if using registry):
```yaml
image: your-registry/uptimewatch-backend:latest
```

---

## 5. Create Secret

```bash
kubectl create secret generic uptimewatch-secrets \
  --from-literal=supabase-db-url='jdbc:postgresql://your-host:port/postgres?user=postgres&password=your-password' \
  --from-literal=redis-url='redis://default:password@host:port' \
  --from-literal=jwt-secret='your-jwt-secret-min-32-chars'
```

---

## 6. Deploy

```bash
cd k8s
kubectl apply -k .
```

---

## 7. Verify

```bash
# Check pods
kubectl get pods -l app=uptimewatch-backend

# Check service
kubectl get services

# View logs
kubectl logs -l app=uptimewatch-backend -f

# Port forward to test
kubectl port-forward service/uptimewatch-backend-service 8080:80

# Test health endpoint
curl http://localhost:8080/api/health
```

---

## 8. Access

### Minikube
```bash
minikube service uptimewatch-backend-service --url
```

### Cloud K8s
```bash
kubectl get service uptimewatch-backend-service
# Use the EXTERNAL-IP
```

---

## Cleanup

```bash
cd k8s
kubectl delete -k .
kubectl delete secret uptimewatch-secrets
```

---

## Full Documentation

See [FROM_SCRATCH_GUIDE.md](FROM_SCRATCH_GUIDE.md) for:
- Detailed tool installation
- Troubleshooting steps
- Production considerations
- External service setup guides
