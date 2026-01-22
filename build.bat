@echo off
echo.
echo ================================
echo   超市管理系统部署脚本
echo ================================
echo.

REM 检查是否安装了 Maven
where mvn >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo 错误: 未找到 Maven。请确保 Maven 已正确安装并添加到 PATH 环境变量。
    pause
    exit /b 1
)

REM 检查是否安装了 Node.js
where node >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo 错误: 未找到 Node.js。请确保 Node.js 已正确安装并添加到 PATH 环境变量。
    pause
    exit /b 1
)

echo 1. 正在构建前端...
cd frontend

REM 安装前端依赖
echo    安装前端依赖...
npm install

REM 构建前端生产版本
echo    构建前端生产版本...
npm run build

if %ERRORLEVEL% neq 0 (
    echo 错误: 前端构建失败
    cd ..
    pause
    exit /b 1
)

echo 前端构建完成。
echo.

echo 2. 正在构建后端...
cd ..

REM 构建后端
echo    清理并构建后端项目...
mvn clean package -DskipTests

if %ERRORLEVEL% neq 0 (
    echo 错误: 后端构建失败
    pause
    exit /b 1
)

echo 后端构建完成。
echo.

echo 3. 正在整合前后端...
echo    复制前端构建文件到后端静态资源目录...

REM 检查前端dist目录是否存在
if not exist "frontend\dist" (
    echo 错误: 前端构建目录不存在
    pause
    exit /b 1
)

REM 创建后端静态资源目录
if not exist "src\main\resources\static" (
    mkdir "src\main\resources\static"
)

REM 复制前端文件到后端静态资源目录
xcopy "frontend\dist" "src\main\resources\static\" /E /I /Y

echo 整合完成。
echo.

echo 4. 重新构建后端以包含前端文件...
mvn clean package -DskipTests

if %ERRORLEVEL% neq 0 (
    echo 错误: 最终构建失败
    pause
    exit /b 1
)

echo.
echo ================================
echo   构建完成！
echo ================================
echo.
echo 现在您可以使用以下命令启动应用：
echo   java -jar target\demo-0.0.1-SNAPSHOT.jar
echo.
echo 应用将运行在 http://localhost:8081
echo.
echo 您也可以将 JAR 文件部署到服务器上运行。
echo.
pause