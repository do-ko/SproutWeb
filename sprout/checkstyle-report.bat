@echo off
setlocal

cd /d "%~dp0"

echo Running Checkstyle...
call mvnw.cmd checkstyle:checkstyle

if errorlevel 1 (
    echo Checkstyle execution failed.
    pause
    exit /b 1
)

set "REPORT=target\reports\checkstyle.html"

if exist "%REPORT%" (
    echo Opening Checkstyle report...
    start "" "%REPORT%"
) else (
    echo Checkstyle report not found.
    pause
    exit /b 1
)

endlocal