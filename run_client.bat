@echo off
setlocal EnableExtensions
cd /d "%~dp0"
set "JAVA_HOME=C:\Program Files\Java\jdk-21.0.12"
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
