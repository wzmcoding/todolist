# MySQL 数据库配置指南

## 📋 前置要求

- MySQL 5.7+ 或 MySQL 8.0+ (推荐 8.0+)
- 确保 MySQL 服务正在运行

## 🚀 快速配置

### 步骤 1: 检查 MySQL 是否运行

**Windows:**
```bash
# 检查服务状态
net start | findstr MySQL

# 启动 MySQL (如果未运行)
net start MySQL80
```

**macOS:**
```bash
# 检查状态
brew services list | grep mysql

# 启动 MySQL
brew services start mysql
# 或
mysql.server start
```

**Linux:**
```bash
# 检查状态
sudo systemctl status mysql

# 启动 MySQL
sudo systemctl start mysql
```

### 步骤 2: 执行数据库初始化脚本

**方法 1: 使用命令行**
```bash
# 登录 MySQL
mysql -u root -p

# 输入密码后,执行初始化脚本
source /path/to/todolist-api/database/init.sql

# 或者一条命令执行
mysql -u root -p < database/init.sql
```

**方法 2: 使用 MySQL Workbench**
1. 打开 MySQL Workbench
2. 连接到本地 MySQL 服务器
3. File → Open SQL Script → 选择 `database/init.sql`
4. 点击闪电图标 ⚡ 执行脚本

**方法 3: 使用 Navicat 或其他 GUI 工具**
1. 连接数据库
2. 打开 SQL 文件并执行

### 步骤 3: 配置应用连接信息

编辑 `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/todolist?useUnicode=true&characterEncoding=utf8mb4&useSSL=false&serverTimezone=Asia/Shanghai
    username: root          # 改为你的 MySQL 用户名
    password: your_password # 改为你的 MySQL 密码
```

**常见配置示例:**

```yaml
# 默认 root 用户
username: root
password: root

# 或使用专用用户
username: todolist_user
password: your_strong_password

# 远程数据库
url: jdbc:mysql://192.168.1.100:3306/todolist?...
```

### 步骤 4: 启动应用

```bash
mvn spring-boot:run
```

成功启动后会看到:
```
TodoList API 启动成功!
访问 Swagger 文档: http://localhost:8080/swagger-ui.html
```

## 🔧 配置说明

### URL 参数详解

```
jdbc:mysql://localhost:3306/todolist?参数1&参数2&参数3
```

| 参数 | 说明 | 推荐值 |
|------|------|--------|
| `useUnicode` | 使用 Unicode 字符集 | `true` |
| `characterEncoding` | 字符编码 | `utf8mb4` |
| `useSSL` | 是否使用 SSL 连接 | `false` (本地开发) |
| `serverTimezone` | 服务器时区 | `Asia/Shanghai` |
| `allowPublicKeyRetrieval` | 允许公钥检索 (MySQL 8.0+) | `true` |

### 连接池配置

```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 10      # 最大连接数
      minimum-idle: 5            # 最小空闲连接数
      connection-timeout: 30000  # 连接超时时间(毫秒)
      idle-timeout: 600000       # 空闲连接超时时间
      max-lifetime: 1800000      # 连接最大生命周期
```

### JPA/Hibernate 配置

```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: update  # 开发: update, 生产: validate
    show-sql: true      # 是否打印 SQL (开发: true, 生产: false)
    properties:
      hibernate:
        format_sql: true           # 格式化 SQL
        dialect: org.hibernate.dialect.MySQLDialect
```

**ddl-auto 选项说明:**

| 值 | 说明 | 使用场景 |
|----|------|----------|
| `create` | 每次启动删除并重建表 | **危险,不推荐** |
| `create-drop` | 启动时创建,关闭时删除 | 测试 |
| `update` | 更新表结构,不删除数据 | 开发环境 |
| `validate` | 验证表结构,不修改 | **生产环境推荐** |
| `none` | 不执行任何操作 | 手动管理 |

## 🔍 验证配置

### 1. 测试数据库连接

登录 MySQL 验证:
```bash
mysql -u root -p

# 执行以下 SQL
USE todolist;
SHOW TABLES;
SELECT COUNT(*) FROM todos;
```

### 2. 查看应用日志

启动应用后,查看日志中的数据库连接信息:
```
HikariPool-1 - Starting...
HikariPool-1 - Start completed.
Hibernate: select ...
```

### 3. 测试 API

```bash
# 创建一条数据
curl -X POST http://localhost:8080/api/todos \
  -H "Content-Type: application/json" \
  -d '{
    "title": "测试 MySQL 连接",
    "priority": "HIGH"
  }'

# 查询数据
curl http://localhost:8080/api/todos
```

然后在 MySQL 中验证:
```sql
SELECT * FROM todos ORDER BY id DESC LIMIT 1;
```

## ⚠️ 常见问题

### 1. 连接被拒绝 (Connection refused)

**原因:** MySQL 服务未启动

**解决:**
```bash
# Windows
net start MySQL80

# macOS
brew services start mysql

# Linux
sudo systemctl start mysql
```

### 2. 访问被拒绝 (Access denied)

**原因:** 用户名或密码错误

**解决:**
```bash
# 重置 root 密码
mysql -u root -p
ALTER USER 'root'@'localhost' IDENTIFIED BY 'new_password';
FLUSH PRIVILEGES;
```

### 3. Unknown database 'todolist'

**原因:** 数据库未创建

**解决:**
```bash
mysql -u root -p < database/init.sql
```

### 4. 时区错误 (The server time zone value)

**原因:** MySQL 时区未配置

**解决方法 1:** 在 URL 中添加 `serverTimezone=Asia/Shanghai`

**解决方法 2:** 配置 MySQL 时区
```sql
SET GLOBAL time_zone = '+8:00';
```

### 5. Public Key Retrieval (MySQL 8.0+)

**错误:** `Public Key Retrieval is not allowed`

**解决:** 在 URL 中添加 `allowPublicKeyRetrieval=true`

### 6. SSL 警告

**警告:** `Establishing SSL connection without server's identity verification`

**解决:** 
- 开发环境: URL 中添加 `useSSL=false`
- 生产环境: 配置正确的 SSL 证书

## 🔐 安全建议

### 生产环境配置

1. **使用专用数据库用户**
```sql
CREATE USER 'todolist_user'@'localhost' IDENTIFIED BY 'strong_password_here';
GRANT ALL PRIVILEGES ON todolist.* TO 'todolist_user'@'localhost';
FLUSH PRIVILEGES;
```

2. **不要在代码中硬编码密码**
```yaml
# 使用环境变量
spring:
  datasource:
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
```

启动时设置:
```bash
export DB_USERNAME=todolist_user
export DB_PASSWORD=strong_password
mvn spring-boot:run
```

3. **使用配置文件管理不同环境**
```yaml
# application-prod.yml (生产环境)
spring:
  datasource:
    url: jdbc:mysql://prod-server:3306/todolist?useSSL=true
  jpa:
    hibernate:
      ddl-auto: validate  # 生产环境使用 validate
    show-sql: false       # 不打印 SQL
```

启动生产环境:
```bash
java -jar todolist-api.jar --spring.profiles.active=prod
```

## 📊 性能优化

### 1. 添加索引 (已在 init.sql 中)
```sql
CREATE INDEX idx_status ON todos(status);
CREATE INDEX idx_priority ON todos(priority);
CREATE INDEX idx_deleted ON todos(deleted);
```

### 2. 配置连接池
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20  # 根据并发量调整
      minimum-idle: 10
```

### 3. 开启查询缓存 (MySQL 配置)
```ini
# my.cnf 或 my.ini
[mysqld]
query_cache_type = 1
query_cache_size = 128M
```

## 🛠️ 维护命令

```sql
-- 查看表结构
DESC todos;

-- 查看表信息
SHOW TABLE STATUS LIKE 'todos';

-- 查看索引
SHOW INDEX FROM todos;

-- 清空测试数据
TRUNCATE TABLE todos;

-- 删除软删除的数据
DELETE FROM todos WHERE deleted = TRUE;

-- 备份数据库
-- mysqldump -u root -p todolist > backup.sql

-- 恢复数据库
-- mysql -u root -p todolist < backup.sql
```

## ✅ 完成检查清单

- [ ] MySQL 服务正在运行
- [ ] 执行了 init.sql 脚本
- [ ] 配置了正确的用户名和密码
- [ ] 应用可以成功启动
- [ ] 可以通过 API 创建和查询数据
- [ ] 数据正确存储在 MySQL 中
