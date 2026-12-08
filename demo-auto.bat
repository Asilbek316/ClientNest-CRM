@echo off
rem Scripted DEMO tour: administrator -> employee -> new customer -> customer feedback.
chcp 65001 >nul
echo Starting the automatic demo, please wait...
cd /d "%~dp0"
if not exist dist\clientnest-crm.jar call build.bat || goto :eof
(echo 1 & echo admin & echo admin123 & echo 4 & echo. & echo 5 & echo 1 & echo 6 & echo license & echo 1 & echo Ali Valiyev & echo +998901234567 & echo Tashkent, Yunusobod 5 & echo B & echo 1,3 & echo 2026-11-20 10:00 & echo 1 & echo 3000 & echo ali12345 & echo 4 & echo Ali & echo 7 & echo 0 & echo 2 & echo 1 & echo liwei123 & echo 1 & echo 2 & echo 3 & echo 0 & echo 3 & echo 7 & echo ali12345 & echo 1 & echo 2 & echo 0 & echo 3 & echo 2 & echo dilnoza123 & echo 3 & echo 2 & echo Please add Uzbek language. & echo 0 & echo 0) | java -jar dist\clientnest-crm.jar --console --demo 
echo.
echo ===== Demo finished. Try it yourself: demo.bat =====
pause
