@echo off
REM ==========================================================
REM  Installs Hostel Food Feedback on Tomcat 10.1 (Windows service)
REM  Right-click this file > "Run as administrator"
REM ==========================================================
set "TOMCAT=C:\Program Files\Apache Software Foundation\Tomcat 10.1_Tomcat10R3"
set "SERVICE=Tomcat10R3"
set "WAR=%~dp0hostel-food-feedback-tomcat10.war"

net session >nul 2>&1
if errorlevel 1 (
    echo.
    echo  Please right-click this file and choose "Run as administrator".
    pause
    exit /b 1
)
if not exist "%TOMCAT%\webapps" (
    echo  Tomcat folder not found: %TOMCAT%
    echo  Open this file in Notepad and fix the TOMCAT line at the top.
    pause
    exit /b 1
)
if not exist "%WAR%" (
    echo  WAR file not found next to this script: %WAR%
    pause
    exit /b 1
)

echo Stopping Tomcat...
net stop %SERVICE%
echo Removing old deployment...
if exist "%TOMCAT%\webapps\hostel-food-feedback.war" del /f /q "%TOMCAT%\webapps\hostel-food-feedback.war"
if exist "%TOMCAT%\webapps\hostel-food-feedback" rmdir /s /q "%TOMCAT%\webapps\hostel-food-feedback"
if exist "%TOMCAT%\work\Catalina\localhost\hostel-food-feedback" rmdir /s /q "%TOMCAT%\work\Catalina\localhost\hostel-food-feedback"
echo Copying new WAR...
copy /y "%WAR%" "%TOMCAT%\webapps\hostel-food-feedback.war"
echo Starting Tomcat...
net start %SERVICE%
echo Waiting 25 seconds for the app to deploy...
timeout /t 25 /nobreak >nul

echo.
echo ===== webapps folder (hostel-food-feedback folder must appear) =====
dir /b "%TOMCAT%\webapps"
echo.
echo ===== last lines of the newest localhost log =====
powershell -NoProfile -Command "$f = Get-ChildItem '%TOMCAT%\logs\localhost.*.log' -ErrorAction SilentlyContinue | Sort-Object LastWriteTime -Descending | Select-Object -First 1; if ($f) { Write-Host $f.FullName; Get-Content $f.FullName -Tail 25 } else { Write-Host 'no localhost log yet' }"
echo.
echo Opening the app in your browser...
start "" "http://localhost:8080/hostel-food-feedback/"
echo.
echo If the page shows 404 again: take a screenshot of THIS window and send it.
pause
