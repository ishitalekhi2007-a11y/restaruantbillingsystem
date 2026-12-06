@echo off
REM ===================================================================
REM Quick Launcher for Chitkara Grand Bistro Web Dashboard
REM Opens index.html in default system browser
REM ===================================================================

echo ===================================================================
echo Opening Chitkara Grand Bistro Restaurant Dashboard in browser...
echo ===================================================================

if exist "%~dp0index.html" (
    start "" "%~dp0index.html"
) else (
    start "" "%~dp0web\index.html"
)
