@echo off
title Fitness Membership ^& Attendance System
echo ========================================================
echo   Starting Fitness Membership ^& Attendance System
echo ========================================================
echo.

where mvn >nul 2>nul
if %errorlevel% equ 0 (
    echo [INFO] Running with system Maven...
    mvn exec:java
) else (
    if exist "C:\Program Files\JetBrains\IntelliJ IDEA 2026.1.3\plugins\maven\lib\maven3\bin\mvn.cmd" (
        echo [INFO] Running with IntelliJ bundled Maven...
        "C:\Program Files\JetBrains\IntelliJ IDEA 2026.1.3\plugins\maven\lib\maven3\bin\mvn.cmd" exec:java
    ) else (
        echo [ERROR] Maven not found. Please open the project in IntelliJ IDEA or install Maven.
        pause
    )
)

pause
