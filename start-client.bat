@echo off
title ChatApp Client
echo Starting ChatApp Client...
cd /d "%~dp0"
mvn javafx:run
pause
