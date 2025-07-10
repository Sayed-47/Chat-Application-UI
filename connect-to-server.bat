@echo off
echo ChatApp Local Network Client Setup
echo ==================================
echo.
echo This will help you connect to the ChatApp server on your local WiFi network
echo.

set /p SERVER_IP="Enter the server's IP address (or press Enter for localhost): "
if "%SERVER_IP%"=="" set SERVER_IP=localhost

echo.
echo Configuring client for server: %SERVER_IP%:8080
echo.

REM Create client configuration for local network
echo server.host=%SERVER_IP% > client.properties
echo server.port=8080 >> client.properties
echo connection.timeout=30000 >> client.properties
echo auto.reconnect=true >> client.properties
echo remember.login=true >> client.properties
echo last.username= >> client.properties

echo Configuration saved to client.properties
echo.
echo Testing connection to server...
java -cp target\classes com.chatapp.utils.HealthCheck %SERVER_IP% 8080

if %ERRORLEVEL% equ 0 (
    echo ✅ Server is reachable
    echo.
    echo Starting ChatApp Client...
    echo Connecting to %SERVER_IP%:8080...
    echo.
    mvn javafx:run
) else (
    echo ❌ Cannot reach server at %SERVER_IP%:8080
    echo.
    echo Please check:
    echo 1. Server is running on %SERVER_IP%
    echo 2. Both devices are on the same WiFi network
    echo 3. Windows Firewall allows Java connections
    echo 4. The IP address is correct
    echo.
    echo To find the server's IP:
    echo - On server PC, run: ipconfig
    echo - Look for "IPv4 Address" under your WiFi adapter
    echo.
    pause
)

if %ERRORLEVEL% neq 0 (
    echo.
    echo Error starting client. Please check the logs above.
    pause
)
