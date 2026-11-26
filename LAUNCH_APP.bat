@echo off
setlocal EnableExtensions
cd /d "%~dp0"
title Bus Crowd Predictor - Startup

echo.
echo ==========================================
echo        BUS CROWD PREDICTOR
echo ==========================================
echo Project folder: %CD%
echo.

where java >nul 2>nul
if errorlevel 1 (
  echo ERROR: Java was not found in PATH.
  echo Install a Java JDK 8 or newer, then restart Windows or sign out and in.
  echo Download: https://adoptium.net/
  goto :failed
)

where javac >nul 2>nul
if errorlevel 1 (
  echo ERROR: javac was not found in PATH.
  echo A JDK is required; installing only a JRE is not enough.
  echo Download: https://adoptium.net/
  goto :failed
)

if not exist "%~dp0src\com\buspredict\Main.java" (
  echo ERROR: Java source files were not found.
  echo Extract the entire ZIP before starting the application.
  goto :failed
)
if not exist "%~dp0web\templates" (
  echo ERROR: web\templates folder is missing.
  goto :failed
)
if not exist "%~dp0web\static" (
  echo ERROR: web\static folder is missing.
  goto :failed
)

if not exist "%~dp0out" mkdir "%~dp0out"
if not exist "%~dp0out" (
  echo ERROR: Could not create the out folder.
  goto :failed
)

echo Java version:
java -version
echo.
echo Compiling project...
javac -encoding UTF-8 -sourcepath "%~dp0src" -d "%~dp0out" "%~dp0src\com\buspredict\Main.java"
if errorlevel 1 (
  echo.
  echo ERROR: Compilation failed. Read the compiler messages above.
  goto :failed
)

echo.
echo Compilation successful.
echo Starting the Bus Crowd Predictor...
echo Keep this window open while using the application.
echo If the browser does not open, use the URL printed by the Java application.
echo.
java -cp "%~dp0out" com.buspredict.Main
echo.
echo The Java application has stopped.
goto :finish

:failed
echo.
echo Startup failed. The window will remain open so you can read the error.

:finish
echo.
pause
exit /b
