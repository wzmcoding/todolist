@echo off
chcp 65001 >nul
echo ========================================
echo  TodoList API 启动脚本 (MySQL版本)
echo ========================================
echo.

REM 检查 MySQL 是否运行
echo [1/3] 检查 MySQL 服务...
sc query MySQL80 | find "RUNNING" >nul
if %errorlevel% == 0 (
    echo ✓ MySQL 服务正在运行
) else (
    echo ✗ MySQL 服务未运行，正在启动...
    net start MySQL80
    if %errorlevel% == 0 (
        echo ✓ MySQL 服务启动成功
    ) else (
        echo ✗ MySQL 服务启动失败，请手动启动
        pause
        exit /b 1
    )
)
echo.

REM 提示数据库配置
echo [2/3] 数据库配置检查...
echo 请确保已执行以下操作:
echo   1. 执行了 database/init.sql 创建数据库
echo   2. 配置了 application.yml 中的用户名密码
echo.
echo 如果还未配置，请按 Ctrl+C 取消，先完成配置
pause
echo.

REM 启动应用
echo [3/3] 启动 Spring Boot 应用...
echo.
mvn spring-boot:run

if %errorlevel% == 0 (
    echo.
    echo ========================================
    echo  启动成功！
    echo  访问 http://localhost:8080/swagger-ui.html
    echo ========================================
) else (
    echo.
    echo ========================================
    echo  启动失败！请检查错误日志
    echo ========================================
)

pause
