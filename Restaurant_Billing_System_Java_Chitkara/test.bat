@echo off
REM ===================================================================
REM Test Script for Chitkara University Syllabus Verification
REM ===================================================================

echo ===================================================================
echo Running Automated Syllabus Verification Test Suite...
echo ===================================================================

if not exist bin\com\restaurant\test\SystemVerificationTest.class (
    echo [NOTICE] Project not compiled yet. Running compile.bat first...
    call compile.bat
)

java -cp "bin;lib/*" com.restaurant.test.SystemVerificationTest

pause
