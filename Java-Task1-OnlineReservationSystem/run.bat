@echo off
setlocal
cd /d "%~dp0"

if not exist "target\online-reservation-system-1.0.0.jar" (
    echo Building Online Reservation System...
    call mvn -q package
    if errorlevel 1 (
        echo Build failed. Make sure Maven and JDK 21 are installed and available on PATH.
        pause
        exit /b 1
    )
)

java -jar "target\online-reservation-system-1.0.0.jar"
