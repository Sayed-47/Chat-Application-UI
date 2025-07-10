@echo off
echo ChatApp Local Network Server
echo ============================
echo.
echo Starting server for local WiFi network testing...
echo This will allow other devices on your WiFi to connect!
echo.

echo Building application...
call mvn clean compile -q

if %ERRORLEVEL% neq 0 (
    echo ❌ Build failed. Please fix the issues and try again.
    pause
    exit /b 1
)

echo ✅ Build successful!
echo.
echo Getting your WiFi IP address...
for /f "tokens=2 delims=:" %%a in ('ipconfig ^| findstr /c:"IPv4 Address"') do set IP=%%a
set IP=%IP:~1%

echo.
echo 🌐 Your server will be accessible at:
echo    • This PC: localhost:8080
echo    • Other devices: %IP%:8080
echo.
echo 📱 Share this IP with other devices: %IP%:8080
echo.
echo Starting server...
echo Press Ctrl+C to stop the server
echo.

REM Run the server
mvn exec:java -Dexec.mainClass="com.chatapp.server.ChatServer"

echo.
echo Server stopped.
pause
