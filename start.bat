@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

cd /d "%~dp0"

set FORCE_BUILD=0
if "%~1"=="--build" set FORCE_BUILD=1

where docker >nul 2>nul
if errorlevel 1 (
  echo Docker was not found. Please install Docker Desktop first.
  pause
  exit /b 1
)

docker compose version >nul 2>nul
if errorlevel 1 (
  echo Docker Compose was not found. Please update Docker Desktop.
  pause
  exit /b 1
)

docker info >nul 2>nul
if errorlevel 1 (
  echo Docker Desktop is not running. Trying to start it...
  if exist "%ProgramFiles%\Docker\Docker\Docker Desktop.exe" (
    start "" "%ProgramFiles%\Docker\Docker\Docker Desktop.exe"
  )
  call :wait_docker
  if errorlevel 1 (
    echo Docker Desktop did not become ready. Please start Docker Desktop manually and run this file again.
    pause
    exit /b 1
  )
)

echo =========================================
echo   MCH Health System One-click Start
echo =========================================
echo [1/3] Starting MySQL, backend and frontend containers...
if "%FORCE_BUILD%"=="1" (
  docker compose -f "%~dp0docker-compose.yml" up --build -d
) else (
  docker compose -f "%~dp0docker-compose.yml" up -d
)
if errorlevel 1 (
  echo Failed to start containers.
  pause
  exit /b 1
)

echo [2/3] Waiting for backend...
call :wait_http "http://localhost:8080/api/user/info" "backend"
if errorlevel 1 goto failed

echo [3/3] Waiting for frontend...
call :wait_http "http://localhost:3000" "frontend"
if errorlevel 1 goto failed

echo.
echo =========================================
echo   System is ready
echo =========================================
echo Frontend: http://localhost:3000
echo Backend:  http://localhost:8080/api
echo.
echo Default accounts, password: 123456
echo   Parent: parent_demo
echo   Doctor: doctor_demo
echo   Admin:  admin_demo
echo.
start "" "http://localhost:3000"
echo The browser has been opened automatically.
echo.
echo Logs:
echo   docker compose -f "%~dp0docker-compose.yml" logs -f backend
echo   docker compose -f "%~dp0docker-compose.yml" logs -f frontend
echo   docker compose -f "%~dp0docker-compose.yml" logs -f mysql
echo.
pause
exit /b 0

:wait_docker
for /l %%i in (1,1,60) do (
  docker info >nul 2>nul
  if not errorlevel 1 exit /b 0
  timeout /t 3 /nobreak >nul
)
exit /b 1

:wait_http
set URL=%~1
set NAME=%~2
for /l %%i in (1,1,40) do (
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$code=0; try { $r=Invoke-WebRequest -UseBasicParsing -Uri '%URL%' -TimeoutSec 3; $code=[int]$r.StatusCode } catch { if ($_.Exception.Response) { $code=[int]$_.Exception.Response.StatusCode.value__ } }; if (@(200,401,403) -contains $code) { exit 0 } else { exit 1 }" >nul 2>nul
  if not errorlevel 1 (
    echo %NAME% is ready.
    exit /b 0
  )
  timeout /t 3 /nobreak >nul
)
echo %NAME% startup timed out.
exit /b 1

:failed
echo Startup timed out. Recent logs:
docker compose -f "%~dp0docker-compose.yml" ps
docker compose -f "%~dp0docker-compose.yml" logs --tail=80
pause
exit /b 1
