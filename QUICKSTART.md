# 快速开始指南

## 📋 前置要求

- JDK 17 或更高版本
- Maven 3.6 或更高版本
- IDE (推荐 IntelliJ IDEA 或 Eclipse)
- (可选) MySQL 数据库

## 🚀 快速启动

### 方式一: 使用 H2 内存数据库 (推荐用于开发测试)

1. **克隆或解压项目**
   ```bash
   cd todolist-api
   ```

2. **启动应用**
   ```bash
   mvn spring-boot:run
   ```

3. **访问应用**
   - API 文档: http://localhost:8080/swagger-ui.html
   - H2 控制台: http://localhost:8080/h2-console
     - JDBC URL: `jdbc:h2:mem:todolist`
     - 用户名: `sa`
     - 密码: (留空)

### 方式二: 使用 MySQL 数据库 (生产环境)

1. **创建数据库**
   ```sql
   CREATE DATABASE todolist CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

2. **修改配置文件**
   
   编辑 `src/main/resources/application-prod.yml`:
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/todolist
       username: your_username
       password: your_password
   ```

3. **使用生产配置启动**
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=prod
   ```

## 🧪 测试 API

### 使用 Swagger UI (推荐)

1. 访问 http://localhost:8080/swagger-ui.html
2. 展开接口列表
3. 点击 "Try it out" 按钮
4. 填写参数
5. 点击 "Execute" 执行

### 使用 cURL

创建 Todo:
```bash
curl -X POST http://localhost:8080/api/todos \
  -H "Content-Type: application/json" \
  -d '{
    "title": "我的第一个任务",
    "description": "开始使用 TodoList",
    "priority": "HIGH"
  }'
```

获取 Todo 列表:
```bash
curl http://localhost:8080/api/todos
```

### 使用 Postman

1. 导入 Postman Collection (可在 Swagger UI 中下载)
2. 或手动创建请求:
   - URL: http://localhost:8080/api/todos
   - Method: POST
   - Headers: Content-Type: application/json
   - Body: 选择 raw JSON 格式

## 📁 项目导入 IDE

### IntelliJ IDEA

1. File → Open
2. 选择项目根目录下的 `pom.xml`
3. 选择 "Open as Project"
4. 等待 Maven 依赖下载完成
5. 右键 `TodoListApplication.java` → Run

### Eclipse

1. File → Import → Maven → Existing Maven Projects
2. 选择项目根目录
3. Finish
4. 右键项目 → Run As → Spring Boot App

### VS Code

1. 安装 Java Extension Pack 和 Spring Boot Extension Pack
2. File → Open Folder
3. 打开项目根目录
4. 按 F5 或使用 Spring Boot Dashboard 启动

## 🔍 核心文件说明

| 文件路径 | 说明 |
|---------|------|
| `pom.xml` | Maven 项目配置文件 |
| `src/main/resources/application.yml` | 应用配置文件 |
| `TodoListApplication.java` | Spring Boot 启动类 |
| `controller/TodoController.java` | REST API 控制器 |
| `service/impl/TodoServiceImpl.java` | 业务逻辑实现 |
| `repository/TodoRepository.java` | 数据访问层 |
| `entity/Todo.java` | 数据库实体类 |
| `dto/` | 数据传输对象 |
| `exception/GlobalExceptionHandler.java` | 全局异常处理器 |

## 📊 数据库表结构

```sql
CREATE TABLE todos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    status VARCHAR(20) NOT NULL,
    priority VARCHAR(20) NOT NULL,
    due_date TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);
```

## 🎯 常见问题

### 1. 端口被占用
修改 `application.yml` 中的端口:
```yaml
server:
  port: 8081  # 改为其他端口
```

### 2. 数据库连接失败
- 检查 MySQL 是否启动
- 检查用户名密码是否正确
- 检查防火墙设置

### 3. Maven 依赖下载失败
- 检查网络连接
- 配置 Maven 镜像源 (settings.xml)
- 清理并重新下载: `mvn clean install`

### 4. Lombok 不生效
- 确保 IDE 已安装 Lombok 插件
- IDEA: File → Settings → Plugins → 搜索 Lombok
- Eclipse: 下载 lombok.jar 并运行安装程序

## 📚 下一步

1. **阅读文档**
   - `README.md` - 项目概览
   - `ARCHITECTURE.md` - 架构说明
   - `API_EXAMPLES.md` - API 使用示例

2. **自定义开发**
   - 添加用户认证 (Spring Security)
   - 添加缓存 (Redis)
   - 添加消息队列 (RabbitMQ)
   - 集成前端框架 (React/Vue)

3. **生产部署**
   - 打包: `mvn clean package`
   - 运行: `java -jar target/todolist-api-1.0.0.jar`
   - Docker 部署
   - 云平台部署 (AWS/Azure/阿里云)

## 💡 提示

- 使用 H2 数据库进行开发,每次重启数据会重置
- 生产环境建议使用 MySQL 或 PostgreSQL
- 定期查看日志文件排查问题
- 使用 Swagger 文档进行 API 测试
