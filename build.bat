@echo off
rem Builds bin\ and dist\clientnest-crm.jar (needs a JDK 8 or newer on PATH)
cd /d "%~dp0"
if exist bin rmdir /s /q bin
mkdir bin
dir /s /b src\main\java\*.java > sources.txt
javac -encoding UTF-8 -source 1.8 -target 1.8 -nowarn -d bin @sources.txt || goto :error
del sources.txt
if not exist dist mkdir dist
echo Main-Class: com.clientnest.crm.Main> manifest.txt
echo Class-Path: lib/mysql-connector-j.jar lib/mariadb-java-client.jar>> manifest.txt
jar cfm dist\clientnest-crm.jar manifest.txt -C bin . || goto :error
del manifest.txt
if not exist dist\lib mkdir dist\lib
copy /y lib\*connector*.jar dist\lib >nul 2>nul
copy /y lib\mariadb-java-client.jar dist\lib >nul
copy /y db.properties dist >nul
echo Build OK: dist\clientnest-crm.jar
goto :eof
:error
echo Build FAILED
exit /b 1
