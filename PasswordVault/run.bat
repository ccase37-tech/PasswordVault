@echo off
setlocal
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
    echo Java JDK 17 or newer is required. Install a JDK, then run this file again.
    pause
    exit /b 1
)

if not exist out mkdir out
javac --module-path lib --add-modules javafx.controls -d out src\PasswordVault.java
if errorlevel 1 (
    echo Could not compile the app.
    pause
    exit /b 1
)

java --module-path lib --add-modules javafx.controls -cp out PasswordVault
if errorlevel 1 pause
