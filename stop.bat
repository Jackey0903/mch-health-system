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

docker compose -f "%~dp0docker-compose.yml" down
if errorlevel 1 (
  echo Failed to stop containers.
  pause
  exit /b 1
)

echo System stopped.
pause
