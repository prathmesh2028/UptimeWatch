# Load environment variables from .env file
$envContent = Get-Content .env
$springBootArgs = @()
foreach ($line in $envContent) {
    if ($line -match '^([^#][^=]+)=(.*)$') {
        $name = $matches[1].Trim()
        $value = $matches[2].Trim()
        Set-Item -Path "env:$name" -Value $value
        # Convert env var name to Spring Boot property name (MONITORING_WORKER_ENABLED -> monitoring.worker.enabled)
        $propName = $name.ToLower() -replace '_', '.'
        $springBootArgs += "-D$propName=$value"
        Write-Host "Loaded: $name" -ForegroundColor Green
    }
}

# Start Spring Boot with properties passed as system properties
Write-Host "`nStarting Spring Boot backend..." -ForegroundColor Cyan
mvn spring-boot:run $springBootArgs
