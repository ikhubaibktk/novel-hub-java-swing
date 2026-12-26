@echo off
rem Double-click to build and start Novel Hub (needs JDK 11 or newer).
cd /d "%~dp0"
javac -encoding UTF-8 -d out -sourcepath src src\novelhub\Main.java
if errorlevel 1 (
    echo.
    echo Build failed. Check that a JDK is installed and "javac" is on your PATH.
    pause
    exit /b 1
)
java -cp out novelhub.Main
if errorlevel 1 pause
