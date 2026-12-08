@echo off
rem Starts ClientNest CRM in a window with the MySQL database from db.properties.
rem If MySQL does not answer, the window opens with demo data instead.
cd /d "%~dp0"
if not exist dist\clientnest-crm.jar call build.bat || goto :eof
start "ClientNest CRM" javaw -Ddb.config=db.properties -jar dist\clientnest-crm.jar
