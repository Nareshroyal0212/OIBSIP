@echo off
setlocal
cd /d "%~dp0"

if not exist "out\com\oasis\exam\Main.class" (
    echo Compiling Online Examination System...
    if not exist "out" mkdir out
    javac -d out src\com\oasis\exam\*.java
    if errorlevel 1 (
        echo Compilation failed. Make sure JDK 21 is installed and available on PATH.
        pause
        exit /b 1
    )
)

java -cp out com.oasis.exam.Main
