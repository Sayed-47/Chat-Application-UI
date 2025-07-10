@echo off
echo ChatApp Network Information
echo ===========================
echo.

echo Getting network information...
echo.

REM Get WiFi IP address
for /f "tokens=2 delims=:" %%a in ('ipconfig ^| findstr /c:"IPv4 Address"') do (
    set IP=%%a
    set IP=!IP:~1!
    if not "!IP!"=="127.0.0.1" (
        echo 🌐 Your WiFi IP Address: !IP!
        echo.
        echo 📱 Share this with other devices: !IP!:8080
        echo.
        echo 🔗 Connection strings:
        echo    • This PC: localhost:8080
        echo    • Other devices: !IP!:8080
        echo.
        goto :found
    )
)

:found
echo.
echo 💡 To start server: start-local-server.bat
echo 💡 To connect client: connect-to-server.bat
echo.

REM Test if port 8080 is available
netstat -an | findstr :8080 >nul
if %ERRORLEVEL% equ 0 (
    echo ⚠️  Port 8080 is already in use
    echo    Stop any existing ChatApp server before starting a new one
) else (
    echo ✅ Port 8080 is available
)

echo.
pause
