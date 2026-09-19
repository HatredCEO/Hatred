@echo off
setlocal EnableExtensions
cd /d "%~dp0"
title Hatred Neuro Training

set "PYTHON_CMD="

call :find_python python ""
if not defined PYTHON_CMD call :find_python py "-3"
if not defined PYTHON_CMD call :find_python python3 ""

if not defined PYTHON_CMD (
    echo Python was not found.
    echo Install Python 3.10+ from:
    echo https://www.python.org/downloads/
    echo.
    echo Important: enable "Add python.exe to PATH" during install.
    echo If Windows opens Microsoft Store, disable App execution aliases for python.exe/python3.exe.
    pause
    exit /b 1
)

echo Using Python: %PYTHON_CMD%

%PYTHON_CMD% -c "import torch, numpy" >nul 2>nul
if errorlevel 1 (
    echo Installing dependencies: torch numpy
    %PYTHON_CMD% -m pip install --upgrade pip
    if errorlevel 1 goto :pip_failed
    %PYTHON_CMD% -m pip install torch numpy
    if errorlevel 1 goto :pip_failed
)

%PYTHON_CMD% "scripts\train_hatred_neuro.py"
set "EXIT_CODE=%ERRORLEVEL%"
echo.
if not "%EXIT_CODE%"=="0" (
    echo Training failed.
) else (
    echo Training finished.
)
pause
exit /b %EXIT_CODE%

:find_python
set "LOOKUP=%~1"
set "EXTRA=%~2"
for /f "delims=" %%P in ('where "%LOOKUP%" 2^>nul') do (
    echo %%P | findstr /i "\\WindowsApps\\" >nul
    if errorlevel 1 (
        call :validate_python "%%P" "%EXTRA%"
        if defined PYTHON_CMD exit /b 0
    )
)
exit /b 0

:validate_python
set "CANDIDATE=%~1"
set "EXTRA=%~2"
"%CANDIDATE%" %EXTRA% -c "import sys; raise SystemExit(0 if sys.version_info >= (3, 10) else 1)" >nul 2>nul
if not errorlevel 1 (
    if "%EXTRA%"=="" (
        set "PYTHON_CMD="%CANDIDATE%""
    ) else (
        set "PYTHON_CMD="%CANDIDATE%" %EXTRA%"
    )
)
exit /b 0

:pip_failed
echo Failed to install dependencies.
pause
exit /b 1
