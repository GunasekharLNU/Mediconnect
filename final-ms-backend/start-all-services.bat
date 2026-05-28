@echo off
title MediConnect Microservices Launcher
echo ============================================================
echo          MediConnect Microservices - Starting All
echo ============================================================
echo.

set BASE_DIR=%~dp0

:: 1. Eureka Discovery Service (port 8761) - must start first
echo [1/7] Starting Eureka Discovery Service (port 8761)...
cd /d "%BASE_DIR%eureka-discovery-service"
start "Eureka Discovery Service - 8761" cmd /k "mvn spring-boot:run"
echo       Waiting 20 seconds for Eureka to initialize...
timeout /t 20 /nobreak >nul
echo       Eureka Discovery Service started.
echo.

:: 2. API Gateway (port 8020)
echo [2/7] Starting API Gateway (port 8020)...
cd /d "%BASE_DIR%api-gatway"
start "API Gateway - 8020" cmd /k "mvn spring-boot:run"
timeout /t 10 /nobreak >nul
echo       API Gateway started.
echo.

:: 3. Auth Service - m1 (port 9069)
echo [3/7] Starting Auth Service (port 9069)...
cd /d "%BASE_DIR%m1"
start "Auth Service (m1) - 9069" cmd /k "mvn spring-boot:run"
timeout /t 5 /nobreak >nul
echo       Auth Service started.
echo.

:: 4. Appointment Service - m2 (port 9169)
echo [4/7] Starting Appointment Service (port 9169)...
cd /d "%BASE_DIR%m2"
start "Appointment Service (m2) - 9169" cmd /k "mvn spring-boot:run"
timeout /t 5 /nobreak >nul
echo       Appointment Service started.
echo.

:: 5. EHR Service - m3 (port 9269)
echo [5/7] Starting EHR Service (port 9269)...
cd /d "%BASE_DIR%m3"
start "EHR Service (m3) - 9269" cmd /k "mvn spring-boot:run"
timeout /t 5 /nobreak >nul
echo       EHR Service started.
echo.

:: 6. Prescription Service - m4 (port 9369)
echo [6/7] Starting Prescription Service (port 9369)...
cd /d "%BASE_DIR%m4"
start "Prescription Service (m4) - 9369" cmd /k "mvn spring-boot:run"
timeout /t 5 /nobreak >nul
echo       Prescription Service started.
echo.

:: 7. Admin Service - m5 (port 9469)
echo [7/7] Starting Admin Service (port 9469)...
cd /d "%BASE_DIR%m5"
start "Admin Service (m5) - 9469" cmd /k "mvn spring-boot:run"
echo       Admin Service started.
echo.

echo ============================================================
echo       All 7 microservices have been launched!
echo ============================================================
echo.
echo   Eureka Dashboard:   http://localhost:8761
echo   API Gateway:         http://localhost:8020
echo   Auth Service:        http://localhost:9069
echo   Appointment Service: http://localhost:9169
echo   EHR Service:         http://localhost:9269
echo   Prescription Service:http://localhost:9369
echo   Admin Service:       http://localhost:9469
echo.
echo   Close each service window individually to stop them,
echo   or run stop-all-services.bat to stop all at once.
echo ============================================================
pause
