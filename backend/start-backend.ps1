# Load environment variables from .env file
$envContent = Get-Content .env
foreach ($line in $envContent) {
    if ($line -match '^([^#][^=]+)=(.*)$') {
        $name = $matches[1].Trim()
        $value = $matches[2].Trim()
        Set-Item -Path "env:$name" -Value $value
        Write-Host "Loaded: $name" -ForegroundColor Green
    }
}

# Start Spring Boot
Write-Host "`nStarting Spring Boot backend..." -ForegroundColor Cyan
mvn spring-boot:run
