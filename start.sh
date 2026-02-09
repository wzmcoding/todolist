#!/bin/bash

echo "========================================"
echo " TodoList API 启动脚本 (MySQL版本)"
echo "========================================"
echo ""

# 检查 MySQL 是否运行
echo "[1/3] 检查 MySQL 服务..."
if command -v systemctl &> /dev/null; then
    # Linux with systemd
    if systemctl is-active --quiet mysql || systemctl is-active --quiet mysqld; then
        echo "✓ MySQL 服务正在运行"
    else
        echo "✗ MySQL 服务未运行，正在启动..."
        sudo systemctl start mysql || sudo systemctl start mysqld
        if [ $? -eq 0 ]; then
            echo "✓ MySQL 服务启动成功"
        else
            echo "✗ MySQL 服务启动失败，请手动启动"
            exit 1
        fi
    fi
elif command -v brew &> /dev/null; then
    # macOS with Homebrew
    if brew services list | grep mysql | grep started &> /dev/null; then
        echo "✓ MySQL 服务正在运行"
    else
        echo "✗ MySQL 服务未运行，正在启动..."
        brew services start mysql
        if [ $? -eq 0 ]; then
            echo "✓ MySQL 服务启动成功"
        else
            echo "✗ MySQL 服务启动失败，请手动启动"
            exit 1
        fi
    fi
else
    # 尝试检查进程
    if pgrep mysqld &> /dev/null; then
        echo "✓ MySQL 进程正在运行"
    else
        echo "⚠ 无法自动检测 MySQL 状态，请手动确认"
    fi
fi
echo ""

# 提示数据库配置
echo "[2/3] 数据库配置检查..."
echo "请确保已执行以下操作:"
echo "  1. 执行了 database/init.sql 创建数据库"
echo "  2. 配置了 application.yml 中的用户名密码"
echo ""
echo "按 Enter 继续，或按 Ctrl+C 取消..."
read -r
echo ""

# 启动应用
echo "[3/3] 启动 Spring Boot 应用..."
echo ""
mvn spring-boot:run

if [ $? -eq 0 ]; then
    echo ""
    echo "========================================"
    echo " 启动成功！"
    echo " 访问 http://localhost:8080/swagger-ui.html"
    echo "========================================"
else
    echo ""
    echo "========================================"
    echo " 启动失败！请检查错误日志"
    echo "========================================"
    exit 1
fi
