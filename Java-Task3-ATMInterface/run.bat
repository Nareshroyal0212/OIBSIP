@echo off
setlocal
cd /d "%~dp0"

if not exist "out\com\oasis\atm\Main.class" (
    echo Compiling ATM Interface...
    if not exist "out" mkdir out
    javac -d out src\com\oasis\atm\*.java
    if errorlevel 1 (
        echo Compilation failed. Make sure JDK 21 is installed and available on PATH.
        pause
        exit /b 1
    )
)

java -cp out com.oasis.atm.Main
pause
