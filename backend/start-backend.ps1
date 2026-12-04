cd "C:\IT\Projects\UptimeWatch\backend"
$env:UPTIMEWATCH_JWT_SECRET="dGVzdFNlY3JldEtleUZvclRlc3RpbmdQdXJwb3Nlc0FuZFN1Y2g="
$env:REDIS_URL="redis://localhost:6379"
mvn spring-boot:run
