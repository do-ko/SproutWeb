@echo off
setlocal

cd /d "%~dp0"

echo Running tests and generating JaCoCo report...
call mvnw.cmd clean test jacoco:report

if errorlevel 1 (
    echo Test execution failed.
    pause
    exit /b 1
)

set "REPORT=target\site\jacoco\index.html"

if exist "%REPORT%" (
    echo Opening JaCoCo report...
    start "" "%REPORT%"
) else (
    echo JaCoCo report not found.
    pause
    exit /b 1
)

endlocal