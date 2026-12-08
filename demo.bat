@echo off
rem ClientNest CRM - DEMO MODE in a window (no MySQL needed, only Java 8+).
rem Data comes from memory (same as sql/seed.sql); nothing is saved.
cd /d "%~dp0"
if not exist dist\clientnest-crm.jar call build.bat || goto :eof
start "ClientNest CRM" javaw -jar dist\clientnest-crm.jar --demo
