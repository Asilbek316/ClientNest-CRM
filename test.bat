@echo off
rem Runs unit tests and system tests (system tests need MySQL with the settings in db.properties).
cd /d "%~dp0"
call build.bat || exit /b 1
if exist test-bin rmdir /s /q test-bin
mkdir test-bin
dir /s /b src\test\java\*.java > tests.txt
javac -encoding UTF-8 -source 1.8 -target 1.8 -nowarn -cp bin;lib\junit-4.13.2.jar -d test-bin @tests.txt || exit /b 1
del tests.txt
set CP=bin;test-bin;lib\junit-4.13.2.jar;lib\hamcrest-core-1.3.jar;lib\mariadb-java-client.jar;lib\mysql-connector-j.jar
java -Ddb.config=db.properties -cp %CP% org.junit.runner.JUnitCore com.clientnest.crm.service.ValidatorTest com.clientnest.crm.service.PasswordHasherTest com.clientnest.crm.service.AuthServiceTest com.clientnest.crm.service.CustomerServiceTest com.clientnest.crm.service.EmployeeServiceTest com.clientnest.crm.service.PerformanceServiceTest com.clientnest.crm.system.JdbcSystemTest com.clientnest.crm.system.ConsoleSystemTest
pause
