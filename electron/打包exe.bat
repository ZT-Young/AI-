@echo off
chcp 65001 >nul
set "PATH=C:\maven\apache-maven-3.9.6\bin;%PATH%"
set "ROOT_DIR=%~dp0.."

echo.
echo ========================================
echo   AI智能客服电商平台 - 打包EXE
echo ========================================
echo.

:: 编译后端
echo [1/3] 编译后端...
cd /d "%ROOT_DIR%\backend"
call mvn clean package -DskipTests -q
cd /d "%ROOT_DIR%\electron"
echo       完成

:: 编译前端
echo [2/3] 编译前端...
cd /d "%ROOT_DIR%\frontend\user-app"
if not exist "node_modules" call npm install
call npm run build
cd /d "%ROOT_DIR%\electron"
echo       完成

:: 打包Electron
echo [3/3] 打包EXE...
if not exist "node_modules" call npm install
call npm run build
echo       完成

echo.
echo ========================================
echo   打包完成！
echo   输出目录: electron/dist
echo ========================================
echo.
pause
