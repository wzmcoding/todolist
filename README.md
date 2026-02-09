# Spring Boot TodoList API

## 项目说明
这是一个符合企业级标准的 Spring Boot TodoList CRUD API 示例项目。

⚠️ **数据库配置**: 本项目已配置使用 **MySQL** 数据库
- 快速开始: 查看 [MYSQL_QUICKSTART.md](MYSQL_QUICKSTART.md)
- 详细配置: 查看 [MYSQL_SETUP.md](MYSQL_SETUP.md)
- 数据库脚本: `database/init.sql`

## 技术栈
- Spring Boot 3.2.0
- Spring Data JPA
- MySQL / H2 Database
- Lombok
- Validation API
- Swagger/OpenAPI 3.0

## 项目结构
```
todolist-api/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── example/
│   │   │           └── todolist/
│   │   │               ├── TodoListApplication.java          # 启动类
│   │   │               ├── controller/                       # 控制器层
│   │   │               │   └── TodoController.java
│   │   │               ├── service/                          # 服务层
│   │   │               │   ├── TodoService.java
│   │   │               │   └── impl/
│   │   │               │       └── TodoServiceImpl.java
│   │   │               ├── repository/                       # 数据访问层
│   │   │               │   └── TodoRepository.java
│   │   │               ├── entity/                           # 实体类
│   │   │               │   └── Todo.java
│   │   │               ├── dto/                              # 数据传输对象
│   │   │               │   ├── TodoCreateDTO.java
│   │   │               │   ├── TodoUpdateDTO.java
│   │   │               │   └── TodoResponseDTO.java
│   │   │               ├── exception/                        # 异常处理
│   │   │               │   ├── GlobalExceptionHandler.java
│   │   │               │   ├── ResourceNotFoundException.java
│   │   │               │   └── BusinessException.java
│   │   │               ├── common/                           # 公共类
│   │   │               │   ├── ApiResponse.java
│   │   │               │   └── PageResponse.java
│   │   │               └── config/                           # 配置类
│   │   │                   └── SwaggerConfig.java
│   │   └── resources/
│   │       ├── application.yml                               # 配置文件
│   │       └── application-dev.yml                           # 开发环境配置
│   └── test/                                                 # 测试
│       └── java/
│           └── com/
│               └── example/
│                   └── todolist/
│                       └── controller/
│                           └── TodoControllerTest.java
├── pom.xml                                                   # Maven 配置
└── README.md
```

## API 接口

### 创建 Todo
- **POST** `/api/todos`
- Request Body:
```json
{
  "title": "完成项目文档",
  "description": "编写完整的技术文档",
  "priority": "HIGH"
}
```

### 获取 Todo 列表
- **GET** `/api/todos?page=0&size=10&status=PENDING`

### 获取单个 Todo
- **GET** `/api/todos/{id}`

### 更新 Todo
- **PUT** `/api/todos/{id}`
- Request Body:
```json
{
  "title": "更新的标题",
  "description": "更新的描述",
  "status": "IN_PROGRESS",
  "priority": "MEDIUM"
}
```

### 删除 Todo
- **DELETE** `/api/todos/{id}`

## 运行项目

### 方式 1: 使用启动脚本 (推荐)
```bash
# Windows
start.bat

# Linux/macOS
./start.sh
```

### 方式 2: 使用 Maven
```bash
mvn spring-boot:run
```

### 访问应用
- **Swagger 文档**: http://localhost:8080/swagger-ui.html
- **API 接口**: http://localhost:8080/api/todos

## 数据库配置
本项目使用 **MySQL** 数据库。

### 快速配置 (3步)
1. **执行初始化脚本**
   ```bash
   mysql -u root -p < database/init.sql
   ```

2. **配置连接信息** (编辑 `application.yml`)
   ```yaml
   spring:
     datasource:
       username: root          # 你的MySQL用户名
       password: your_password # 你的MySQL密码
   ```

3. **启动应用**
   ```bash
   # Windows
   start.bat
   
   # Linux/macOS
   ./start.sh
   ```
   
4. 命令行运行打包
```bash
mvn spring-boot:run 
mvn clean package
java -jar xxx.jar
```

详细配置指南请查看 [MYSQL_SETUP.md](MYSQL_SETUP.md)
