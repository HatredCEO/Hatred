@echo off
setlocal EnableExtensions
cd /d "%~dp0"
title Hatred Client
echo ========================================
echo   Launching Hatred Client (1.21.4 Fabric)
echo ========================================
call gradlew.bat runClient
if errorlevel 1 (
    echo.
    echo [ERROR] Client exited with error code %ERRORLEVEL%.
    pause
)
