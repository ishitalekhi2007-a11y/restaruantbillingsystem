@echo off
REM ===================================================================
REM Compilation Script for Chitkara University Restaurant Management System
REM Compiles all Java source files into the bin/ directory
REM ===================================================================

echo ===================================================================
echo Compiling Restaurant Billing and Table Management System...
echo ===================================================================

if not exist bin mkdir bin

javac -encoding UTF-8 -cp ".;lib/*" -d bin src\com\restaurant\*.java src\com\restaurant\config\*.java src\com\restaurant\model\*.java src\com\restaurant\model\enums\*.java src\com\restaurant\discount\*.java src\com\restaurant\exception\*.java src\com\restaurant\comparator\*.java src\com\restaurant\dao\*.java src\com\restaurant\service\*.java src\com\restaurant\thread\*.java src\com\restaurant\test\*.java

if %ERRORLEVEL% EQU 0 (
    echo.
    echo [SUCCESS] Build completed successfully!
    echo Class files generated in bin/
) else (
    echo.
    echo [ERROR] Compilation failed! Please check error messages above.
    pause
    exit /b %ERRORLEVEL%
)

echo ===================================================================
echo You can now execute run.bat to start the system or test.bat to run tests.
echo ===================================================================
pause
