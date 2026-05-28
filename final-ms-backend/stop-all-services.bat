@echo off
title MediConnect Microservices - Stop All
echo ============================================================
echo         MediConnect Microservices - Stopping All
echo ============================================================
echo.

echo Killing all Spring Boot processes on service ports...
echo.

for %%p in (8761 8020 9069 9169 9269 9369 9469) do (
    echo Stopping service on port %%p...
    for /f "tokens=5" %%a in ('netstat -ano ^| findstr :%%p ^| findstr LISTENING') do (
        taskkill /F /PID %%a >nul 2>&1
    )
)

echo.
echo ============================================================
echo         All microservices have been stopped.
echo ============================================================
pause
