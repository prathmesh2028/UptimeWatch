# UptimeWatch Backend - Kubernetes Deployment

This directory contains Kubernetes manifests for deploying the UptimeWatch backend.

**Important:** This deployment uses **external managed services** for the database and cache:
- **Supabase PostgreSQL** - External managed database
- **Redis** - External managed cache (Redis Cloud, Upstash, etc.)

Only the backend application is deployed in Kubernetes.

## Prerequisites

- Kubernetes cluster (minikube, kind, GKE, EKS, AKS, etc.)
- kubectl configured to access your cluster
- Docker installed
- **Supabase PostgreSQL database** (external managed service)
- **Redis instance** (external - Redis Cloud, Upstash, or self-hosted)

## Quick Start

### 1. Build the Docker Image

From the project root:

```bash
# Build backend image
cd backend
docker build -t uptimewatch-backend:latest .

# If using a registry, tag and push
docker tag uptimewatch-backend:latest your-registry/uptimewatch-backend:latest
docker push your-registry/uptimewatch-backend:latest
```

### 2. Set Up External Services

#### Supabase PostgreSQL

Since Supabase is a managed service, you need your connection string:

1. Go to your Supabase project dashboard
2. Navigate to Settings → Database
3. Find the "Connection string" for PostgreSQL
4. Format: `jdbc:postgresql://[project-ref].supabase.co:5432/postgres?user=postgres&password=[db-password]`

#### Redis

Use a managed Redis service (recommended for production):

**Options:**
- **Redis Cloud** (redis.com) - Free tier available
- **Upstash** (upstash.com) - Free tier with REST API
- **ElastiCache** (AWS) - For AWS deployments
- **Azure Cache for Redis** - For Azure deployments

**Get your Redis URL:**
- Format: `redis://default:[password]@[host]:[port]` or `rediss://` for TLS

### 3. Create Kubernetes Secret

Replace the placeholder values with your actual Supabase and Redis credentials:

```bash
kubectl create secret generic uptimewatch-secrets \
  --from-literal=supabase-db-url='jdbc:postgresql://your-project-ref.supabase.co:5432/postgres?user=postgres&password=your-db-password' \
  --from-literal=redis-url='redis://default:your-redis-password@your-redis-host:6379' \
  --from-literal=jwt-secret='your-jwt-secret-key-minimum-32-characters-long'
```

**Note:** Use `rediss://` instead of `redis://` if your Redis instance requires TLS (recommended for production).

### 3. Update Configuration

Edit `configmap.yaml` to set:
- `APP_CORS_ALLOWED_ORIGINS` - Add your frontend domain (currently set to Vercel app)
- `APP_COOKIE_SECURE` - Set to `true` if using HTTPS
- `APP_COOKIE_SAME_SITE` - Set to `None` for cross-domain deployments
- Monitoring settings (optional, defaults are reasonable for most use cases)

### 4. Deploy to Kubernetes

```bash
cd k8s

# Apply all manifests
kubectl apply -k .

# Or apply individually
kubectl apply -f backend-deployment.yaml
kubectl apply -f backend-service.yaml
kubectl apply -f configmap.yaml
kubectl apply -f hpa.yaml
```

### 5. Verify Deployment

```bash
# Check pods
kubectl get pods -l app=uptimewatch-backend

# Check service
kubectl get services

# Check logs
kubectl logs -l app=uptimewatch-backend -f

# Port forward to test locally
kubectl port-forward service/uptimewatch-backend-service 8080:80
```

## Architecture

```
Internet → LoadBalancer Service → Backend Pods (2-10 replicas)
                                       ↓
                          ┌──────────┴──────────┐
                          ↓                     ↓
                  Supabase PostgreSQL    Redis (external)
                  (external/cloud)       (Redis Cloud/Upstash)
```

## Components

- **backend-deployment.yaml**: Deploys 2 replicas of the backend with resource limits and health checks
- **backend-service.yaml**: LoadBalancer service exposing the backend on port 80
- **configmap.yaml**: Configuration for monitoring, CORS, and cookies
- **hpa.yaml**: Horizontal Pod Autoscaler (2-10 replicas based on CPU/memory)
- **network-policy.yaml**: Allows outbound traffic to external services (Supabase, Redis)
- **secret-template.yaml**: Template for creating secrets (do not commit actual values)

## External Services

The backend connects to these external managed services (not deployed in Kubernetes):

| Service | Purpose | Recommended Options |
|---------|---------|-------------------|
| **Supabase PostgreSQL** | Primary database | [supabase.com](https://supabase.com) - Free tier available |
| **Redis** | Session storage & caching | [Redis Cloud](https://redis.com), [Upstash](https://upstash.com) - Free tiers available |

## Resource Limits

Each pod:
- Memory: 512Mi request, 1Gi limit
- CPU: 250m request, 1000m limit

## Scaling

The HPA automatically scales between 2-10 replicas based on:
- CPU utilization > 70%
- Memory utilization > 80%

## External Services Setup

### Supabase Setup

1. Create a project at [supabase.com](https://supabase.com)
2. Go to Project Settings → Database
3. Copy the connection string
4. Enable connection pooling if needed (in Production)

### Redis Setup (Recommended Services)

#### Redis Cloud (Free Tier)
1. Sign up at [redis.com](https://redis.com)
2. Create a free database
3. Get connection string from "Database Details"
4. Copy the Redis URL

#### Upstash (Free Tier)
1. Sign up at [upstash.com](https://upstash.com)
2. Create a Redis database
3. Get REST URL or Redis URL from dashboard
4. For standard Redis client, use the Redis URL

#### For self-hosted Redis
If you have Redis running elsewhere:
```bash
# Get your Redis connection details
redis-url: "redis://your-redis-host:6379"
# Or with password
redis-url: "redis://:password@your-redis-host:6379"
```

## Production Considerations

1. **Image Registry**: Use a proper registry (Docker Hub, ECR, GCR, ACR)
2. **Ingress**: Consider using an Ingress controller (NGINX, Traefik) instead of LoadBalancer
3. **TLS**: Enable HTTPS with cert-manager or cloud-provider certificates
4. **Redis**: Use a managed Redis service (Redis Cloud, Upstash, ElastiCache)
5. **Database**: Keep using Supabase or migrate to cloud PostgreSQL
6. **Monitoring**: Add Prometheus + Grafana for observability
7. **Logging**: Add EFK/ELK stack for centralized logging

## Ingress Example (Optional)

If using NGINX Ingress Controller:

```yaml
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: uptimewatch-backend-ingress
  annotations:
    cert-manager.io/cluster-issuer: "letsencrypt-prod"
spec:
  tls:
  - hosts:
    - api.uptimewatch.com
    secretName: uptimewatch-tls
  rules:
  - host: api.uptimewatch.com
    http:
      paths:
      - path: /
        pathType: Prefix
        backend:
          service:
            name: uptimewatch-backend-service
            port:
              number: 80
```

## Testing External Services Connectivity

Before deploying, verify your backend can connect to external services:

```bash
# Test Supabase connection from a pod
kubectl run -it --rm supabase-test --image=postgres:15 --restart=Never -- \
  psql "jdbc:postgresql://your-project.supabase.co:5432/postgres?user=postgres&password=your-password"

# Test Redis connection from a pod
kubectl run -it --rm redis-test --image=redis:7-alpine --restart=Never -- \
  redis-cli -h your-redis-host -p 6379 -a your-password ping
```

## Troubleshooting

```bash
# Check pod status
kubectl describe pod <pod-name>

# View logs
kubectl logs <pod-name>

# Check events
kubectl get events --sort-by=.metadata.creationTimestamp

# Test connectivity
kubectl run -it --rm debug --image=curlimages/curl --restart=Never -- curl http://uptimewatch-backend-service/api/health
```

## Cleanup

```bash
cd k8s
kubectl delete -k .
kubectl delete secret uptimewatch-secrets
```
