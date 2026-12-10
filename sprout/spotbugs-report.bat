@echo off
setlocal

cd /d "%~dp0"

echo Running SpotBugs...
call mvnw.cmd compile spotbugs:spotbugs -Dspotbugs.htmlOutput=true

if errorlevel 1 (
    echo SpotBugs execution failed.
    pause
    exit /b 1
)

set "REPORT=target\reports\spotbugs.html"

if exist "%REPORT%" (
    echo Opening SpotBugs report...
    start "" "%REPORT%"
) else (
    echo SpotBugs report not found.
    pause
    exit /b 1
)

endlocal