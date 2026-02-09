# MySQL 快速启动参考

## ⚡ 3步快速启动

### 1️⃣ 创建数据库
```bash
mysql -u root -p < database/init.sql
```
或者登录后执行:
```sql
source database/init.sql
```

### 2️⃣ 配置连接信息
编辑 `src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    username: root          # 你的MySQL用户名
    password: your_password # 你的MySQL密码
```

### 3️⃣ 启动应用
```bash
# Windows
start.bat

# Linux/macOS
./start.sh

# 或手动启动
mvn spring-boot:run
```

## 📝 默认配置
- **数据库名**: todolist
- **端口**: 3306
- **字符集**: utf8mb4
- **表**: todos (包含5条测试数据)

## 🔧 修改密码
```yaml
# application.yml
password: root  # 改为你的密码
```

## ✅ 验证
访问 http://localhost:8080/swagger-ui.html

## ❓ 遇到问题？
查看 MYSQL_SETUP.md 获取详细帮助

## 📊 测试数据
数据库已包含5条测试数据：
- 完成项目文档 (高优先级)
- 代码审查 (中优先级)
- 部署到生产环境 (紧急)
- 周会准备 (低优先级)
- 修复登录Bug (已完成)
