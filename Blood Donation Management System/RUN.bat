@echo off
color 0A
cls
echo.
echo ================================================
echo  BLOOD DONATION MANAGEMENT SYSTEM
echo ================================================
echo.
echo ACCESS LINKS:
echo.
echo Computer:  http://localhost:8080/
echo.
echo Phone:     http://10.108.139.53:8080/
echo.
echo ================================================
echo Starting server on port 8080...
echo Press Ctrl+C to stop
echo ================================================
echo.
cd /d "%~dp0"
mvn jetty:run
pause
