@echo off
setlocal
cd /d "%~dp0"

if not exist "out\com\oasis\guessing\Main.class" (
    echo Compiling Number Guessing Game...
    if not exist "out" mkdir out
    javac -d out src\com\oasis\guessing\*.java
    if errorlevel 1 (
        echo Compilation failed. Make sure JDK 21 is installed and available on PATH.
        pause
        exit /b 1
    )
)

java -cp out com.oasis.guessing.Main
