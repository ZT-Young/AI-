@echo off
set "PATH=C:\maven\apache-maven-3.9.6\bin;%PATH%"
set "ROOT_DIR=%~dp0"

echo.
echo ========================================
echo   AI智能客服电商平台
echo ========================================
echo.
echo   [1] 启动网页版
echo   [2] 启动Electron桌面版
echo   [3] 打包成EXE
echo   [0] 退出
echo.
echo ========================================
echo.

set /p choice="请选择: "

if "%choice%"=="1" goto web
if "%choice%"=="2" goto electron
if "%choice%"=="3" goto build
if "%choice%"=="0" goto end

echo 无效选择！
pause
goto end

:web
echo.
echo 启动网页版...
echo.

:: Check and start MySQL
netstat -an | find ":3306" | find "LISTENING" >nul 2>&1
if %errorlevel% neq 0 (
    echo Starting MySQL...
    start /min "" "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysqld.exe" --datadir="C:\ProgramData\MySQL\MySQL Server 8.4\Data"
    timeout /t 3 /nobreak >nul
)

:: Build backend if not exist
if not exist "%ROOT_DIR%backend\target\ecommerce-ai-platform-1.0.0.jar" (
    echo [1/3] Building backend...
    cd /d "%ROOT_DIR%backend"
    call mvn clean package -DskipTests -q
    cd /d "%ROOT_DIR%"
) else (
    echo [1/3] Backend ready
)

:: Install frontend if not exist
if not exist "%ROOT_DIR%frontend\user-app\node_modules" (
    echo [2/3] Installing frontend...
    cd /d "%ROOT_DIR%frontend\user-app"
    call npm install
    cd /d "%ROOT_DIR%"
) else (
    echo [2/3] Frontend ready
)

:: Start backend
echo [3/3] Starting services...
cd /d "%ROOT_DIR%backend"
start "Backend" java -jar target\ecommerce-ai-platform-1.0.0.jar

:: Wait for backend
echo Waiting for backend...
set /a "count=0"
:wait1
timeout /t 1 /nobreak >nul
netstat -an | find ":8080" | find "LISTENING" >nul 2>&1
if %errorlevel% equ 0 goto ok1
set /a "count+=1"
if !count! lss 30 goto wait1
:ok1

:: Start frontend
cd /d "%ROOT_DIR%frontend\user-app"
start "Frontend" cmd /c "npm run dev"

:: Wait for frontend
timeout /t 3 /nobreak >nul

:: Open browser
start http://localhost:3000

echo.
echo ========================================
echo   Platform started!
echo   http://localhost:3000
echo ========================================
echo.
pause
goto end

:electron
echo.
echo 启动Electron桌面版...
echo.
cd /d "%ROOT_DIR%electron"
call "启动Electron.bat"
goto end

:build
echo.
echo 打包EXE...
echo.
cd /d "%ROOT_DIR%electron"
call "打包exe.bat"
goto end

:end
