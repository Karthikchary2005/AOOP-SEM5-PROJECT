@echo off
setlocal
cd /d "%~dp0"
if not exist out mkdir out
echo Compiling Personal Expense Tracker...
javac -encoding UTF-8 -d out src\com\personalexpense\*.java
if errorlevel 1 (
    echo.
    echo Compilation failed. Please check that JDK 21 is installed.
    pause
    exit /b 1
)
echo.
echo Starting Personal Expense Tracker...
java -cp out com.personalexpense.Main
pause
