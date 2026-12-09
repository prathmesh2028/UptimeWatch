# Security Policy

## Reporting Vulnerabilities

If you discover a security vulnerability, please report it responsibly:

1. **Do not** create a public issue
2. **Do not** disclose the vulnerability publicly
3. **Send an email** to: badheprathmesh2028@gmail.com
4. Include details about the vulnerability and steps to reproduce

## Security Best Practices

### For Developers

1. **Never commit secrets**
   - All `.env` files are in `.gitignore`
   - Use `.env.example` as a template
   - Never hardcode credentials in code

2. **Environment Variables**
   - Use different secrets for different environments
   - Rotate secrets regularly
   - Use strong, randomly generated secrets

3. **Dependencies**
   - Keep dependencies updated
   - Run `npm audit` and `mvn dependency-check` regularly
   - Review security advisories

4. **Authentication**
   - JWT tokens expire after 30 minutes
   - Sessions stored in Redis with TTL
   - Token denylist for logout functionality

### For Production

1. **HTTPS Only**
   - Always use HTTPS in production
   - Set `APP_COOKIE_SECURE=true`
   - Use secure Redis connection (`rediss://`)

2. **CORS Configuration**
   - Only allow your frontend domain
   - Remove localhost origins in production
   - Use exact domain matching

3. **Database Security**
   - Use Supabase connection pooling
   - Enable database encryption
   - Regular backups via Supabase

4. **Redis Security**
   - Use authenticated Redis connections
   - Enable TLS for Redis
   - Configure firewall rules

## Supported Versions

Currently supported versions:
- Frontend: Latest from main branch
- Backend: Latest from main branch

Security updates will be provided for the latest version only.

## Security Features

### Implemented
- ✅ JWT-based authentication
- ✅ Redis session management
- ✅ Token denylist on logout
- ✅ CORS protection
- ✅ Secure cookie configuration
- ✅ Input validation
- ✅ SQL injection prevention (JPA/Hibernate)
- ✅ XSS protection (React)
- ✅ CSRF protection (Spring Security)

### Future Enhancements
- [ ] Rate limiting
- [ ] Two-factor authentication
- [ ] IP-based access control
- [ ] Security headers (CSP, HSTS, etc.)
- [ ] Audit logging
- [ ] Password strength enforcement

## Secret Management

### Local Development
- Secrets stored in `.env` files (gitignored)
- Use `.env.example` as template
- Do not commit actual secrets

### Production
- Use Render environment variables
- Use Vercel environment variables
- Secrets encrypted at rest
- Secrets never exposed in logs

## Compliance

This application follows:
- OWASP Top 10 security guidelines
- GDPR data protection principles
- Secure by design principles

## License

This project is licensed under the MIT License - see LICENSE file for details.
