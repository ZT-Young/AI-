@echo off
chcp 65001 >nul
set "PATH=C:\maven\apache-maven-3.9.6\bin;%PATH%"
set "ROOT_DIR=%~dp0.."

echo.
echo ========================================
echo   AI智能客服电商平台 - Electron启动
echo ========================================
echo.

:: 检查并编译后端
echo [1/4] 检查后端...
if not exist "%ROOT_DIR%\backend\target\ecommerce-ai-platform-1.0.0.jar" (
    echo       编译后端...
    cd /d "%ROOT_DIR%\backend"
    call mvn clean package -DskipTests -q
    cd /d "%ROOT_DIR%\electron"
) else (
    echo       后端已就绪
)

:: 检查并编译前端
echo [2/4] 检查前端...
if not exist "%ROOT_DIR%\frontend\user-app\dist" (
    echo       编译前端...
    cd /d "%ROOT_DIR%\frontend\user-app"
    if not exist "node_modules" call npm install
    call npm run build
    cd /d "%ROOT_DIR%\electron"
) else (
    echo       前端已就绪
)

:: 安装Electron依赖
echo [3/4] 检查Electron...
if not exist "node_modules" (
    echo       安装Electron...
    call npm install
) else (
    echo       Electron已就绪
)

:: 启动Electron
echo [4/4] 启动应用...
echo.
echo 正在启动，请稍候...
call npm start

pause
