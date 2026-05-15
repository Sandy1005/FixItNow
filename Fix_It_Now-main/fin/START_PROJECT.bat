@echo off
REM FixItNow - Quick Start Script
REM This script starts both backend and frontend servers

echo ========================================
echo    FixItNow - Startup Script
echo ========================================
echo.

REM Check Java installation
echo [1/4] Checking Java 17...
"C:\Program Files\Java\jdk-17\bin\java.exe" -version
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Java 17 not found!
    pause
    exit /b 1
)
echo Java 17 found!
echo.

REM Check Node.js installation
echo [2/4] Checking Node.js...
node --version
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Node.js not found!
    pause
    exit /b 1
)
echo Node.js found!
echo.

REM Start Backend
echo [3/4] Starting Backend Server...
echo Backend will run at: http://localhost:8080/api
echo Database Console at: http://localhost:8080/api/h2-console
echo.
cd /d "%~dp0backend"
start "FixItNow Backend" cmd /k "echo Starting Backend... && "C:\Program Files\Java\jdk-17\bin\java.exe" -jar target\fixitnow-backend-1.0.0.jar --spring.profiles.active=test"

REM Wait for backend to start
echo Waiting for backend to initialize (10 seconds)...
timeout /t 10 /nobreak > nul

REM Start Frontend
echo [4/4] Starting Frontend Application...
echo Frontend will run at: http://localhost:3000
echo.
cd /d "%~dp0frontend"
start "FixItNow Frontend" cmd /k "npm start"

echo.
echo ========================================
echo    FixItNow Started Successfully!
echo ========================================
echo.
echo Backend:  http://localhost:8080/api
echo Frontend: http://localhost:3000
echo H2 Console: http://localhost:8080/api/h2-console
echo.
echo Database Credentials:
echo   JDBC URL: jdbc:h2:mem:fixitnow_test_db
echo   Username: sa
echo   Password: password
echo.
echo Press any key to exit this window...
echo Note: Backend and Frontend will continue running in separate windows
pause > nul
