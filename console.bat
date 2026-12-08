@echo off
rem Console (text) version of ClientNest CRM. Add --demo for data without MySQL: console.bat --demo
chcp 65001 >nul
cd /d "%~dp0"
if not exist dist\clientnest-crm.jar call build.bat || goto :eof
java -Ddb.config=db.properties -jar dist\clientnest-crm.jar --console %*
pause
