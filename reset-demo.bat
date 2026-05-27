@echo off
chcp 65001 >nul
setlocal

cd /d "%~dp0"

where docker >nul 2>nul
if errorlevel 1 (
  echo Docker was not found.
  pause
  exit /b 1
)

docker compose version >nul 2>nul
if errorlevel 1 (
  echo Docker Compose was not found.
  pause
  exit /b 1
)

echo This will delete database and uploaded demo files.
choice /c YN /m "Continue"
if errorlevel 2 exit /b 0

docker compose -f "%~dp0docker-compose.yml" down -v --remove-orphans
if errorlevel 1 (
  echo Failed to reset containers.
  pause
  exit /b 1
)

docker compose -f "%~dp0docker-compose.yml" up --build -d
if errorlevel 1 (
  echo Failed to rebuild containers.
  pause
  exit /b 1
)

echo Demo data reset. Open http://localhost:3000 after services are ready.
pause
