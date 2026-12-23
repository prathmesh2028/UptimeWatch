# UptimeWatch Backend on Kubernetes - Complete From-Scratch Guide

This guide covers everything from zero to a running UptimeWatch backend on Kubernetes.

---

## Phase 1: Prerequisites & Tools Installation

### Required Tools

Install these tools on your local machine:

#### 1. Git (Version Control)
```bash
# Windows: Download from https://git-scm.com/download/win
# Or use winget:
winget install Git.Git

# Linux (Ubuntu/Debian):
sudo apt update && sudo apt install git

# macOS:
brew install git
```

#### 2. Docker (For building images)
```bash
# Windows: Download Docker Desktop from https://www.docker.com/products/docker-desktop
# Or use winget:
winget install Docker.DockerDesktop

# Linux:
curl -fsSL https://get.docker.com -o get-docker.sh
sudo sh get-docker.sh

# macOS:
brew install --cask docker
```

#### 3. kubectl (Kubernetes CLI)
```bash
# Windows (using winget):
winget install Kubernetes.kubectl

# Linux:
curl -LO "https://dl.k8s.io/release/$(curl -L -s https://dl.k8s.io/release/stable.txt)/bin/linux/amd64/kubectl"
sudo install -o root -g root -m 0755 kubectl /usr/local/bin/kubectl

# macOS:
brew install kubectl

# Verify installation:
kubectl version --client
```

#### 4. Kubernetes Cluster

Choose one of these options:

**Option A: Minikube (Local Development)**
```bash
# Windows: Download from https://minikube.sigs.k8s.io/docs/start/
# Or use winget:
winget install Kubernetes.minikube

# Linux:
curl -LO https://storage.googleapis.com/minikube/releases/latest/minikube-linux-amd64
sudo install minikube-linux-amd64 /usr/local/bin/minikube

# macOS:
brew install minikube

# Start cluster:
minikube start
```

**Option B: Kind (Local - Docker-based)**
```bash
# Install:
go install sigs.k8s.io/kind@v0.20.0

# Or download binary from https://kind.sigs.k8s.io/docs/user/quick-start/

# Create cluster:
kind create cluster
```

**Option C: Cloud Provider (Production)**
- **GKE (Google Cloud)**: https://cloud.google.com/kubernetes-engine
- **EKS (AWS)**: https://aws.amazon.com/eks/
- **AKS (Azure)**: https://azure.microsoft.com/services/kubernetes-service
- Follow your cloud provider's setup guide

#### 5. Java 23 & Maven (For local testing - optional)
```bash
# If you want to build locally without Docker:
# Windows: Download JDK 23 from https://adoptium.net/
# Linux:
sudo apt install openjdk-23-jdk maven

# macOS:
brew install openjdk@23 maven
```

---

## Phase 2: Get the Code

### Clone the Repository

```bash
# Clone the repository
git clone https://github.com/prathmesh2028/UptimeWatch.git

# Navigate to the project
cd UptimeWatch

# Verify structure
ls
# You should see: backend/, src/, k8s/, package.json, etc.
```

### Verify Kubernetes Manifests

```bash
# Check k8s directory exists
ls k8s

# You should see:
# - backend-deployment.yaml
# - backend-service.yaml
# - configmap.yaml
# - hpa.yaml
# - network-policy.yaml
# - secret-template.yaml
# - kustomization.yaml
# - README.md
# - ARCHITECTURE.md
```

---

## Phase 3: Set Up External Services

The backend requires two external managed services:

### 3.1 Set Up Supabase (PostgreSQL Database)

#### Step 1: Create Supabase Account
1. Go to https://supabase.com
2. Click "Start your project"
3. Sign up with GitHub or email

#### Step 2: Create a Project
1. Click "New Project"
2. Enter project name: `uptimewatch`
3. Choose database password (save this!)
4. Select region closest to you
5. Click "Create new project"
6. Wait 1-2 minutes for project to be ready

#### Step 3: Get Connection String
1. Go to your project dashboard
2. Navigate to **Settings** → **Database**
3. Find "Connection string" section
4. Copy the **URI** format
5. It should look like:
   ```
   postgresql://postgres.[project-ref]:[password]@aws-0-[region].pooler.supabase.com:6543/postgres
   ```

#### Step 4: Convert to JDBC Format
The backend needs JDBC format. Convert it:
```
jdbc:postgresql://postgres.[project-ref].aws-0-[region].pooler.supabase.com:6543/postgres?user=postgres&password=[your-password]
```

**Example:**
```
jdbc:postgresql://postgres.abcxyz123.aws-0-us-east-1.pooler.supabase.com:6543/postgres?user=postgres&password=MySecurePassword123
```

### 3.2 Set Up Redis (Session Storage)

Choose one of these options:

#### Option A: Redis Cloud (Recommended - Free Tier)

1. Go to https://redis.com
2. Click "Try Free"
3. Sign up for an account
4. Create a new database:
   - Name: `uptimewatch-redis`
   - Cloud provider: AWS/GCP/Azure
   - Region: Same as your K8s cluster
   - Tier: Free (30MB)
5. Click "Create Database"
6. Wait for database to be ready
7. Click "Connect" → "External connection"
8. Copy the connection string:
   ```
   redis://default:[password]@[host]:[port]
   ```

**Example:**
```
redis://default:abc123def456@redis-12345.c1.us-east-1-2.ec2.redislabs.com:12345
```

#### Option B: Upstash (Alternative - Free Tier)

1. Go to https://upstash.com
2. Click "Sign Up"
3. Create a new Redis database:
   - Name: `uptimewatch`
   - Region: Choose closest to you
4. Click "Create"
5. Go to "Details" tab
6. Copy "REST URL" or "Redis URL"
7. Format: `redis://default:[password]@[host]:[port]`

#### Option C: Self-Hosted Redis (Not Recommended for Production)

If you have Redis running elsewhere:
```
redis://[host]:[port]
# Or with password:
redis://:[password]@[host]:[port]
```

---

## Phase 4: Build Docker Image

### Option A: Build Locally (For Minikube/Kind)

```bash
# Navigate to backend directory
cd backend

# Build the Docker image
docker build -t uptimewatch-backend:latest .

# For Minikube, load image into cluster:
minikube image load uptimewatch-backend:latest

# For Kind, load image into cluster:
kind load docker-image uptimewatch-backend:latest --name kind

# Verify image
docker images | grep uptimewatch
```

### Option B: Build and Push to Registry (For Cloud K8s)

#### Using Docker Hub:

```bash
# Login to Docker Hub
docker login

# Tag image
docker tag uptimewatch-backend:latest your-dockerhub-username/uptimewatch-backend:latest

# Push image
docker push your-dockerhub-username/uptimewatch-backend:latest

# Update deployment.yaml to use your image:
# image: your-dockerhub-username/uptimewatch-backend:latest
```

#### Using GitHub Container Registry (GHCR):

```bash
# Login to GHCR
echo $GITHUB_TOKEN | docker login ghcr.io -u your-username --password-stdin

# Tag image
docker tag uptimewatch-backend:latest ghcr.io/your-username/uptimewatch-backend:latest

# Push image
docker push ghcr.io/your-username/uptimewatch-backend:latest

# Update deployment.yaml to use:
# image: ghcr.io/your-username/uptimewatch-backend:latest
```

#### Using AWS ECR:

```bash
# Login to ECR
aws ecr get-login-password --region us-east-1 | docker login --username AWS --password-stdin your-account-id.dkr.ecr.us-east-1.amazonaws.com

# Tag image
docker tag uptimewatch-backend:latest your-account-id.dkr.ecr.us-east-1.amazonaws.com/uptimewatch-backend:latest

# Push image
docker push your-account-id.dkr.ecr.us-east-1.amazonaws.com/uptimewatch-backend:latest
```

---

## Phase 5: Configure Kubernetes

### Step 1: Verify Cluster Connection

```bash
# Check cluster is running
kubectl cluster-info

# Check nodes
kubectl get nodes

# Should see at least 1 node in "Ready" state
```

### Step 2: Update Configuration

Edit `k8s/configmap.yaml`:

```bash
# Open the file
nano k8s/configmap.yaml
# Or use your preferred editor: code, vim, etc.
```

Update these values:
```yaml
# Add your frontend domain(s)
APP_CORS_ALLOWED_ORIGINS: "http://localhost:5173,https://your-frontend-domain.com"

# Set to true if using HTTPS
APP_COOKIE_SECURE: "false"

# Set to None for cross-domain deployments over HTTPS
APP_COOKIE_SAME_SITE: "Lax"
```

### Step 3: Update Image in Deployment (If Using Registry)

Edit `k8s/backend-deployment.yaml`:

```bash
nano k8s/backend-deployment.yaml
```

Change line 18:
```yaml
# From:
image: uptimewatch-backend:latest

# To (if using registry):
image: your-dockerhub-username/uptimewatch-backend:latest
# or
image: ghcr.io/your-username/uptimewatch-backend:latest
```

---

## Phase 6: Create Kubernetes Secret

Replace the placeholders with your actual credentials:

```bash
kubectl create secret generic uptimewatch-secrets \
  --from-literal=supabase-db-url='jdbc:postgresql://postgres.abcxyz123.aws-0-us-east-1.pooler.supabase.com:6543/postgres?user=postgres&password=YourDBPassword' \
  --from-literal=redis-url='redis://default:abc123def456@redis-12345.c1.us-east-1-2.ec2.redislabs.com:12345' \
  --from-literal=jwt-secret='generate-a-secure-random-jwt-secret-at-least-32-characters-long'
```

**Tips:**
- Generate JWT secret: `openssl rand -base64 32`
- Use `rediss://` instead of `redis://` if your Redis requires TLS
- Verify secret was created: `kubectl get secret uptimewatch-secrets`

---

## Phase 7: Deploy to Kubernetes

### Step 1: Apply All Manifests

```bash
# Navigate to k8s directory
cd k8s

# Apply all manifests using kustomize
kubectl apply -k .

# Or apply individually:
kubectl apply -f backend-deployment.yaml
kubectl apply -f backend-service.yaml
kubectl apply -f configmap.yaml
kubectl apply -f hpa.yaml
kubectl apply -f network-policy.yaml
```

### Step 2: Verify Deployment

```bash
# Check pods are running
kubectl get pods -l app=uptimewatch-backend

# Expected output:
# NAME                                  READY   STATUS    RESTARTS   AGE
# uptimewatch-backend-xxx-xxx           1/1     Running   0          30s
# uptimewatch-backend-yyy-yyy           1/1     Running   0          30s

# Check service
kubectl get services

# Expected output:
# NAME                          TYPE           EXTERNAL-IP   PORT(S)        AGE
# uptimewatch-backend-service   LoadBalancer   <pending>     80:xxxxx/TCP  30s

# Check HPA
kubectl get hpa

# Check network policy
kubectl get networkpolicy
```

### Step 3: Get External IP (Cloud K8s Only)

For cloud providers (GKE, EKS, AKS), wait for LoadBalancer to get an external IP:

```bash
# Watch for external IP
kubectl get service uptimewatch-backend-service -w

# Wait until EXTERNAL-IP shows an IP address (not <pending>)
```

### Step 4: Access the Service

#### For Minikube:
```bash
# Get service URL
minikube service uptimewatch-backend-service --url

# Or port forward:
kubectl port-forward service/uptimewatch-backend-service 8080:80

# Access at: http://localhost:8080
```

#### For Kind:
```bash
# Port forward:
kubectl port-forward service/uptimewatch-backend-service 8080:80

# Access at: http://localhost:8080
```

#### For Cloud K8s:
```bash
# Use the external IP from the service
curl http://EXTERNAL-IP/api/health

# Or access via browser: http://EXTERNAL-IP
```

---

## Phase 8: Verify Everything Works

### Step 1: Check Health Endpoint

```bash
# Port forward (if needed)
kubectl port-forward service/uptimewatch-backend-service 8080:80

# Test health endpoint
curl http://localhost:8080/api/health

# Expected response: {"status":"UP"} or similar
```

### Step 2: Check Logs

```bash
# View logs from all pods
kubectl logs -l app=uptimewatch-backend -f

# Look for:
# - Application started successfully
# - Connected to Supabase
# - Connected to Redis
# - Monitoring worker started
```

### Step 3: Test Database Connection

```bash
# Check logs for database connection errors
kubectl logs -l app=uptimewatch-backend | grep -i "database\|supabase"

# Should see successful connection messages
```

### Step 4: Test Redis Connection

```bash
# Check logs for Redis connection errors
kubectl logs -l app=uptimewatch-backend | grep -i "redis"

# Should see successful connection messages
```

---

## Phase 9: Troubleshooting

### Pods Not Starting

```bash
# Describe pod to see events
kubectl describe pod <pod-name>

# Common issues:
# - Image pull error: Check image name and registry access
# - CrashLoopBackOff: Check logs for application errors
# - Pending: Check node resources
```

### Database Connection Errors

```bash
# Check secret has correct values
kubectl get secret uptimewatch-secrets -o yaml

# Test connectivity from pod
kubectl run -it --rm debug --image=postgres:15 --restart=Never -- \
  psql "jdbc:postgresql://your-project.supabase.co:5432/postgres?user=postgres&password=your-password"
```

### Redis Connection Errors

```bash
# Test connectivity from pod
kubectl run -it --rm redis-test --image=redis:7-alpine --restart=Never -- \
  redis-cli -h your-redis-host -p 6379 -a your-password ping
```

### Service Not Accessible

```bash
# Check service endpoints
kubectl get endpoints uptimewatch-backend-service

# Check pod selector matches
kubectl get pods --show-labels

# Should see pods with label: app=uptimewatch-backend
```

---

## Phase 10: Cleanup

### Delete Deployment

```bash
cd k8s
kubectl delete -k .

# Delete secret
kubectl delete secret uptimewatch-secrets

# Verify cleanup
kubectl get all
kubectl get secrets
```

### Delete Local Images (Optional)

```bash
docker rmi uptimewatch-backend:latest
```

---

## Summary Checklist

- [ ] Git installed and repository cloned
- [ ] Docker installed and working
- [ ] kubectl installed and configured
- [ ] Kubernetes cluster running (Minikube/Kind/Cloud)
- [ ] Supabase project created and connection string obtained
- [ ] Redis instance created and connection string obtained
- [ ] Docker image built and loaded/pushed
- [ ] ConfigMap updated with CORS settings
- [ ] Kubernetes secret created with credentials
- [ ] Manifests applied to cluster
- [ ] Pods running and healthy
- [ ] Service accessible
- [ ] Health endpoint responding
- [ ] Database connection working
- [ ] Redis connection working

---

## Next Steps

1. **Configure Frontend**: Update your frontend `.env` with the backend URL
2. **Set Up Ingress**: For production, use an Ingress controller instead of LoadBalancer
3. **Enable TLS**: Use cert-manager for HTTPS
4. **Add Monitoring**: Set up Prometheus and Grafana
5. **Configure Alerts**: Set up alerts for pod failures
6. **Database Migrations**: Ensure Flyway migrations run successfully

---

## Additional Resources

- [Kubernetes Documentation](https://kubernetes.io/docs/)
- [Supabase Documentation](https://supabase.com/docs)
- [Redis Cloud Documentation](https://redis.com/docs)
- [Minikube Guide](https://minikube.sigs.k8s.io/docs/)
- [kubectl Cheat Sheet](https://kubernetes.io/docs/reference/kubectl/cheatsheet/)
