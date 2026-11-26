@echo off
setlocal
cd /d "%~dp0"
rem Run the real launcher in a persistent Command Prompt window.
rem This keeps the error visible even if the inner script exits unexpectedly.
start "Bus Crowd Predictor" cmd.exe /k ""%~dp0LAUNCH_APP.bat""
exit /b
