# UptimeWatch Kubernetes Architecture

## Overview

The UptimeWatch backend is deployed on Kubernetes while relying on external managed services for database and caching.

## Architecture Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                     Kubernetes Cluster                       │
│                                                              │
│  ┌──────────────────────────────────────────────────────┐  │
│  │         LoadBalancer Service (Port 80)                │  │
│  └────────────────────┬─────────────────────────────────┘  │
│                       │                                      │
│  ┌────────────────────┴─────────────────────────────────┐  │
│  │          Backend Pods (2-10 replicas)                  │  │
│  │  ┌─────────┐  ┌─────────┐  ┌─────────┐               │  │
│  │  │ Pod 1   │  │ Pod 2   │  │ Pod N   │  ...          │  │
│  │  │ :8080   │  │ :8080   │  │ :8080   │               │  │
│  │  └────┬────┘  └────┬────┘  └────┬────┘               │  │
│  └───────┼────────────┼────────────┼──────────────────────┘  │
│          │            │            │                         │
└──────────┼────────────┼────────────┼─────────────────────────┘
           │            │            │
           └────────────┴────────────┘
                    │
                    ▼
┌─────────────────────────────────────────────────────────────┐
│                  External Managed Services                   │
│                                                              │
│  ┌──────────────────────┐    ┌──────────────────────┐      │
│  │   Supabase           │    │   Redis               │      │
│  │   PostgreSQL         │    │   (Redis Cloud/       │      │
│  │   (Database)         │    │    Upstash/etc)      │      │
│  │                      │    │   (Session Store)     │      │
│  │  - Users             │    │                      │      │
│  │  - Monitors          │    │  - JWT Sessions       │      │
│  │  - Monitor Checks    │    │  - Session Data       │      │
│  │  - Incidents         │    │                      │      │
│  │  - Activity Events   │    │                      │      │
│  └──────────────────────┘    └──────────────────────┘      │
└─────────────────────────────────────────────────────────────┘
```

## Kubernetes Components

### Deployed in K8s:
- **Backend Deployment**: Spring Boot application pods
- **Service**: LoadBalancer to expose backend
- **ConfigMap**: Application configuration
- **Secret**: Credentials for external services
- **HPA**: Auto-scaling based on CPU/memory
- **NetworkPolicy**: Allow outbound traffic to external services

### External (Not in K8s):
- **Supabase PostgreSQL**: Managed database service
- **Redis**: Managed cache service

## Connection Flow

1. **User Request** → LoadBalancer → Backend Pod
2. **Backend** → Supabase (PostgreSQL) for data operations
3. **Backend** → Redis for session management
4. **Backend** → Monitored websites (HTTP health checks)

## Benefits of This Architecture

### Why External Services?
- **Simplicity**: No need to manage database/cache in K8s
- **Reliability**: Managed services handle backups, scaling, HA
- **Cost**: Free tiers available for both Supabase and Redis
- **Performance**: Optimized infrastructure by cloud providers
- **Focus**: K8s only needs to manage the application

### Why Kubernetes for Backend?
- **Scalability**: Auto-scale based on load (HPA)
- **Availability**: Multiple replicas for high availability
- **Resource Management**: CPU/memory limits and requests
- **Health Checks**: Automatic pod restart on failures
- **Rolling Updates**: Zero-downtime deployments
- **Portability**: Works on any K8s provider

## Service Recommendations

### Supabase (PostgreSQL)
- **Free Tier**: 500MB database, 1GB bandwidth
- **Production**: Starts at $25/month
- **Features**: Built-in auth, real-time, storage
- **Website**: https://supabase.com

### Redis Options

#### Redis Cloud
- **Free Tier**: 30MB storage, 25 connections
- **Production**: Starts at $7/month
- **Features**: Full Redis feature set, persistence
- **Website**: https://redis.com

#### Upstash
- **Free Tier**: 10K commands/day, 256MB storage
- **Production**: Pay per request
- **Features**: Edge locations, REST API
- **Website**: https://upstash.com

#### ElastiCache (AWS)
- **Best for**: AWS-native deployments
- **Features**: Full Redis compatibility, cluster mode
- **Website**: https://aws.amazon.com/elasticache/

## Network Connectivity

### Outbound Traffic Required
Backend pods need outbound access to:
- Supabase PostgreSQL (port 5432)
- Redis (port 6379 or TLS port)
- Monitored websites (HTTP/HTTPS ports 80/443)

### Network Policy
The included `network-policy.yaml` allows:
- DNS resolution (UDP port 53)
- All outbound traffic (for external services and monitored websites)

### Security Notes
- Use TLS (rediss://) for Redis in production
- Supabase provides TLS by default
- Consider restricting outbound IPs if possible
- Use VPC peering for cloud provider services
