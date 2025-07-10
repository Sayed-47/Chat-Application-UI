@echo off
title ChatApp Server
echo Starting ChatApp Server...
cd /d "%~dp0"
mvn exec:java -Dexec.mainClass=com.chatapp.server.ChatServer
pause
