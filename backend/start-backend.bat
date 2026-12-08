@echo off
REM Load environment variables from .env file
for /f "tokens=1,2 delims==" %%a in (.env) do (
    if not "%%a"=="" if not "%%a:~0,1%"=="#" (
        set %%a=%%b
        echo Set env var: %%a
    )
)

REM Start Spring Boot
echo.
echo Starting Spring Boot backend...
mvn spring-boot:run
