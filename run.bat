@echo off
rem Starts ClientNest CRM. Edit db.properties first (MySQL user and password).
cd /d "%~dp0"
chcp 65001 >nul
if not exist dist\clientnest-crm.jar call build.bat
java -Ddb.config=db.properties -jar dist\clientnest-crm.jar
pause
