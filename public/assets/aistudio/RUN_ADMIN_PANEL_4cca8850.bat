@echo off
cd /d "%~dp0"
if not exist node_modules (
  echo Installing project files for the first run...
  call npm ci
  if errorlevel 1 pause & exit /b 1
)
start "AHSAN TOPUP BD - Admin Panel" cmd /k "npm run dev -- --host 127.0.0.1 --strictPort"
timeout /t 3 >nul
start http://127.0.0.1:5173/admin.html
