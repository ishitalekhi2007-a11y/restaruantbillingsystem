@echo off
REM ===================================================================
REM Launch Script for Interactive Console Application
REM ===================================================================

echo ===================================================================
echo Starting Chitkara Grand Bistro Restaurant Management System...
echo ===================================================================

if not exist bin\com\restaurant\Main.class (
    echo [NOTICE] Project not compiled yet. Running compile.bat first...
    call compile.bat
)

java -cp "bin;lib/*" com.restaurant.Main

pause
