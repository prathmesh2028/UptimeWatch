# UptimeWatch - Production Readiness Checklist

Use this checklist to verify your project is ready for production deployment.

## Pre-Deployment Checklist

### Code Repository

- [ ] Code pushed to GitHub
- [ ] `.gitignore` includes all `.env` files
- [ ] `.gitignore` includes `target/` directory
- [ ] `.gitignore` includes `node_modules/` directory
- [ ] `.gitignore` includes `dist/` directory
- [ ] No secrets committed to GitHub
- [ ] No hardcoded credentials in code
- [ ] `.gitattributes` configured for consistent line endings

### Environment Variables

- [ ] `backend/.env.example` created (template without secrets)
- [ ] `.env.example` created (template without secrets)
- [ ] All required environment variables documented
- [ ] Production values ready for Render/Vercel dashboards

### Backend Configuration

- [ ] `backend/render.yaml` created for API service
- [ ] `backend/render-worker.yaml` created for monitoring worker
- [ ] `MONITORING_WORKER_ENABLED=false` in API service config
- [ ] `MONITORING_WORKER_ENABLED=true` in worker config
- [ ] CORS origins configured for production domain
- [ ] Cookie security settings for HTTPS (`APP_COOKIE_SECURE=true`)
- [ ] SameSite cookie policy set to `None` for cross-domain

### Frontend Configuration

- [ ] `vercel.json` created
- [ ] `VITE_API_BASE_URL` will be set to production API URL
- [ ] Build command configured
- [ ] Output directory configured

### Database

- [ ] Supabase project created
- [ ] Database connection string obtained
- [ ] Flyway migrations tested locally
- [ ] Schema version verified (should be at v10)
- [ ] Connection pooling configured (Session pooler)

### Redis

- [ ] Redis instance created (local or Render)
- [ ] Redis URL obtained
- [ ] Redis connection tested locally

## Security Checklist

### Authentication

- [ ] JWT secret generated with sufficient entropy
- [ ] JWT secret stored securely (not in code)
- [ ] JWT expiration configured (30 minutes)
- [ ] Session validation with Redis implemented
- [ ] Token denylist/denylist implemented

### CORS

- [ ] CORS origins restricted to specific domains
- [ ] CORS configured for production frontend URL
- [ ] Credentials allowed for cookies

### Cookies

- [ ] Secure flag set to `true` for production
- [ ] SameSite set to `None` for cross-domain
- [ ] HttpOnly flag set (if applicable)

### Database

- [ ] Database credentials not hardcoded
- [ ] Connection string uses environment variables
- [ ] Connection pooling enabled
- [ ] Database access restricted (Supabase RLS)

### API Security

- [ ] Input validation on all endpoints
- [ ] SQL injection protection (JPA/Hibernate)
- [ ] XSS protection (React escaping)
- [ ] CSRF protection implemented
- [ ] Rate limiting considered (future enhancement)

### Monitoring Security

- [ ] SSRF protection implemented
- [ ] DNS rebinding prevention implemented
- [ ] Private IP ranges blocked
- [ ] Cloud metadata endpoints blocked
- [ ] Port restrictions enforced (80, 443 only)
- [ ] Redirect validation implemented

## Monitoring Engine Checklist

### Worker Configuration

- [ ] @EnableScheduling added to main application
- [ ] MonitoringScheduler properly configured
- [ ] Worker heartbeat table created (migration V10)
- [ ] Worker heartbeat service implemented
- [ ] Diagnostics endpoint implemented
- [ ] Startup verification logs added

### Database Queries

- [ ] SKIP LOCKED used for monitor claiming
- [ ] Due monitor query includes PENDING status
- [ ] Lease expiration cleanup implemented
- [ ] Next check scheduling correct

### State Machine

- [ ] PENDING → UP transition tested
- [ ] PENDING/UP → DOWN transition tested (2 failures)
- [ ] DOWN → UP transition tested (2 successes)
- [ ] Incident creation on DOWN
- [ ] Incident resolution on UP recovery

### Check Execution

- [ ] HTTP client with timeout implemented
- [ ] Response time measurement accurate
- [ ] Error categorization implemented
- [ ] Check result persistence working
- [ ] Monitor state updates working

## Deployment Checklist

### Render API Service

- [ ] Web service created in Render
- [ ] GitHub repository connected
- [ ] Build command: `mvn clean package -DskipTests`
- [ ] Start command: `java -jar target/uptimewatch-backend-1.0.0.jar`
- [ ] Root directory: `backend`
- [ ] All environment variables set
- [ ] `MONITORING_WORKER_ENABLED=false`
- [ ] Deployment successful
- [ ] Service accessible at URL
- [ ] Health endpoint responding

### Render Worker Service

- [ ] Background worker created in Render
- [ ] GitHub repository connected
- [ ] Build command: `mvn clean package -DskipTests`
- [ ] Start command: `java -jar target/uptimewatch-backend-1.0.0.jar`
- [ ] Root directory: `backend`
- [ ] All environment variables set (same as API)
- [ ] `MONITORING_WORKER_ENABLED=true`
- [ ] Deployment successful
- [ ] Worker logs show initialization
- [ ] Worker heartbeat updating

### Render Redis

- [ ] Redis instance created
- [ ] Redis URL copied to API env vars
- [ ] Redis URL copied to worker env vars
- [ ] Redis connection tested

### Vercel Frontend

- [ ] Project created in Vercel
- [ ] GitHub repository connected
- [ ] Build command: `npm run build`
- [ ] Output directory: `dist`
- [ ] `VITE_API_BASE_URL` set to API URL
- [ ] Deployment successful
- [ ] Frontend accessible at URL
- [ ] Frontend can connect to API

## Post-Deployment Checklist

### API Verification

- [ ] Health endpoint responding: `GET /api/health`
- [ ] Auth endpoints working: `POST /api/auth/register`, `POST /api/auth/login`
- [ ] CORS headers correct
- [ ] Session management working
- [ ] Monitor CRUD operations working
- [ ] Dashboard data loading

### Worker Verification

- [ ] Worker logs show startup messages
- [ ] Worker heartbeat table has RUNNING status
- [ ] Worker heartbeat updating regularly
- [ ] Monitors being claimed
- [ ] HTTP checks executing
- [ ] Check results persisting
- [ ] Monitor status transitioning

### Database Verification

- [ ] Monitors table has data
- [ ] Monitor checks table has data
- [ ] Worker heartbeat table has data
- [ ] Incidents table has data (if any downtime)
- [ ] All indexes created
- [ ] Foreign keys working

### Frontend Verification

- [ ] Login working
- [ ] Dashboard loading
- [ ] Monitors displaying
- [ ] Monitor creation working
- [ ] Monitor updates working
- [ ] Monitor deletion working
- [ ] Pause/resume working
- [ ] Check history loading
- [ ] Incidents displaying
- [ ] Response times displaying

### End-to-End Testing

- [ ] Create new monitor
- [ ] Verify monitor transitions from PENDING to UP/DOWN
- [ ] Verify last check time updates
- [ ] Verify response time displays
- [ ] Test downtime detection (optional)
- [ ] Test recovery (optional)
- [ ] Verify activity events recorded

## Ongoing Monitoring

### Health Checks

- [ ] Set up external monitoring (UptimePing, Pingdom, etc.)
- [ ] Monitor API endpoint availability
- [ ] Monitor worker heartbeat freshness
- [ ] Monitor database connectivity
- [ ] Monitor Redis connectivity

### Logging

- [ ] Review Render API logs regularly
- [ ] Review Render worker logs regularly
- [ ] Review Vercel logs regularly
- [ ] Set up log aggregation (optional)
- [ ] Set up error tracking (optional)

### Alerts

- [ ] Configure alerts for API downtime
- [ ] Configure alerts for worker failure
- [ ] Configure alerts for database issues
- [ ] Configure alerts for high error rates

### Maintenance

- [ ] Schedule regular database backups
- [ ] Monitor database size
- [ ] Clean up old check records (retention policy)
- [ ] Monitor Redis memory usage
- [ ] Review and update dependencies

## Documentation

- [ ] DEPLOYMENT_GUIDE.md complete
- [ ] LOCAL_EXECUTION_INSTRUCTIONS.md complete
- [ ] MONITORING_FIX_REPORT.md complete
- [ ] README.md updated with deployment info
- [ ] Environment variables documented
- [ ] Troubleshooting guide available

## Cost Management

- [ ] Review Render usage
- [ ] Review Vercel usage
- [ ] Review Supabase usage
- [ ] Set up budget alerts
- [ ] Review monthly costs

## Backup and Recovery

- [ ] Database backups configured (Supabase)
- [ ] Backup verification tested
- [ ] Recovery procedure documented
- [ ] Disaster recovery plan in place

## Compliance

- [ ] Terms of service reviewed
- [ ] Privacy policy in place (if collecting user data)
- [ ] Data retention policy defined
- [ ] GDPR compliance considered (if EU users)

## Final Sign-Off

- [ ] All checklist items completed
- [ ] Stakeholder approval obtained
- [ ] Production deployment scheduled
- [ ] Rollback plan documented
- [ ] Post-deployment monitoring scheduled

---

## Notes

- This checklist should be reviewed before each production deployment
- Update checklist items as needed for your specific requirements
- Keep a record of completed checklists for audit purposes
- Review and update this checklist regularly as the project evolves
