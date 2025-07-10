@echo off
echo ========================================
echo    ChatApp - Maven Setup Assistant
echo ========================================
echo.
echo This script will help you download and setup Maven to run the full ChatApp.
echo.
echo STEP 1: Download Maven
echo ----------------------
echo 1. Go to: https://maven.apache.org/download.cgi
echo 2. Download "Binary zip archive" (apache-maven-3.x.x-bin.zip)
echo 3. Extract to C:\maven (or any folder)
echo.
echo STEP 2: Add Maven to PATH
echo -------------------------
echo 1. Press Windows + R, type "sysdm.cpl" and press Enter
echo 2. Click "Advanced" tab, then "Environment Variables"
echo 3. Under "System Variables", find "Path" and click "Edit"
echo 4. Click "New" and add: C:\maven\bin (or your Maven folder\bin)
echo 5. Click OK on all windows
echo.
echo STEP 3: Verify Installation
echo ---------------------------
echo 1. Open a new Command Prompt
echo 2. Type: mvn --version
echo 3. You should see Maven version information
echo.
echo STEP 4: Run ChatApp
echo -------------------
echo Once Maven is installed, you can run:
echo   mvn clean install     (to download dependencies)
echo   mvn javafx:run        (to run the client)
echo   mvn exec:java -Dexec.mainClass="com.chatapp.server.ChatServer"  (to run server)
echo.
echo ========================================
echo Alternative: Use VS Code Java Extension
echo ========================================
echo.
echo VS Code can also manage Maven dependencies automatically:
echo 1. Make sure "Extension Pack for Java" is installed
echo 2. Open the project in VS Code
echo 3. VS Code will prompt to sync/reload
echo 4. Use Ctrl+Shift+P -> "Java: Reload Projects"
echo 5. Right-click on ChatClientApp.java -> "Run Java"
echo.
pause
