@echo off
echo Starting ChatApp Server...
echo.
echo To run this application you need Maven installed.
echo.
echo Please install Maven from: https://maven.apache.org/download.cgi
echo.
echo Or use your IDE's built-in Maven support to run the application.
echo.
echo To run manually after Maven installation:
echo 1. mvn clean compile  (to compile)
echo 2. mvn exec:java -Dexec.mainClass="com.chatapp.server.ChatServer"  (to run server)
echo 3. mvn javafx:run  (to run client)
echo.
pause
