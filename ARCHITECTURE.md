# 项目架构说明

## 企业级分层架构

```
┌─────────────────────────────────────────────────────────┐
│                    前端应用层                              │
│  (React/Vue/Angular - 调用 RESTful API)                  │
└─────────────────────────────────────────────────────────┘
                           ↓ HTTP Request
┌─────────────────────────────────────────────────────────┐
│                   Controller 层                          │
│  - 接收 HTTP 请求                                         │
│  - 参数验证 (@Valid)                                      │
│  - 调用 Service 层                                        │
│  - 返回统一响应格式                                        │
└─────────────────────────────────────────────────────────┘
                           ↓
┌─────────────────────────────────────────────────────────┐
│                   Service 层                             │
│  - 业务逻辑处理                                           │
│  - 事务管理 (@Transactional)                             │
│  - DTO 与 Entity 转换                                     │
│  - 调用 Repository 层                                     │
└─────────────────────────────────────────────────────────┘
                           ↓
┌─────────────────────────────────────────────────────────┐
│                 Repository 层                            │
│  - 数据访问接口                                           │
│  - 继承 JpaRepository                                    │
│  - 自定义查询方法                                         │
└─────────────────────────────────────────────────────────┘
                           ↓
┌─────────────────────────────────────────────────────────┐
│                   数据库层                                │
│  (MySQL / H2 / PostgreSQL)                              │
└─────────────────────────────────────────────────────────┘
```

## 代码分层职责

### 1. Controller 层 (控制器层)
**职责**: 接收和处理 HTTP 请求

**特点**:
- 使用 `@RestController` 注解
- 使用 `@RequestMapping` 定义 URL 路径
- 使用 `@Valid` 进行参数校验
- 返回统一的 `ApiResponse<T>` 格式
- 不包含业务逻辑,只负责请求转发

**示例**:
```java
@RestController
@RequestMapping("/api/todos")
public class TodoController {
    
    @PostMapping
    public ApiResponse<TodoResponseDTO> createTodo(@Valid @RequestBody TodoCreateDTO dto) {
        TodoResponseDTO response = todoService.createTodo(dto);
        return ApiResponse.success(response);
    }
}
```

### 2. Service 层 (服务层)
**职责**: 业务逻辑处理

**特点**:
- 使用 `@Service` 注解
- 使用 `@Transactional` 管理事务
- 负责 DTO 和 Entity 之间的转换
- 包含核心业务逻辑
- 调用 Repository 层进行数据操作

**示例**:
```java
@Service
@Transactional
public class TodoServiceImpl implements TodoService {
    
    private final TodoRepository todoRepository;
    
    public TodoResponseDTO createTodo(TodoCreateDTO dto) {
        Todo todo = convertToEntity(dto);
        Todo savedTodo = todoRepository.save(todo);
        return TodoResponseDTO.fromEntity(savedTodo);
    }
}
```

### 3. Repository 层 (数据访问层)
**职责**: 数据库操作

**特点**:
- 使用 `@Repository` 注解
- 继承 `JpaRepository<Entity, ID>`
- 使用 `@Query` 定义自定义查询
- 自动实现基本的 CRUD 操作
- 支持方法名查询

**示例**:
```java
@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {
    
    @Query("SELECT t FROM Todo t WHERE t.status = :status AND t.deleted = false")
    Page<Todo> findByStatus(@Param("status") TodoStatus status, Pageable pageable);
}
```

### 4. Entity 层 (实体层)
**职责**: 数据库表映射

**特点**:
- 使用 `@Entity` 注解
- 使用 `@Table` 指定表名
- 使用 `@Column` 定义字段属性
- 包含数据库字段的 getter/setter
- 可使用 Lombok 简化代码

### 5. DTO 层 (数据传输对象)
**职责**: 前后端数据交换

**特点**:
- 与前端 JSON 结构对应
- 使用 Bean Validation 注解进行校验
- 分为 CreateDTO, UpdateDTO, ResponseDTO
- 不暴露敏感字段
- 与 Entity 解耦

### 6. Exception 层 (异常处理)
**职责**: 统一异常处理

**特点**:
- 使用 `@RestControllerAdvice` 全局捕获
- 定义业务异常类
- 返回统一的错误响应格式

## 关键设计模式

### 1. DTO 模式
- **CreateDTO**: 创建时的请求对象,包含必填字段验证
- **UpdateDTO**: 更新时的请求对象,字段可选
- **ResponseDTO**: 返回给前端的对象,可能包含额外计算字段

### 2. 统一响应格式
```json
{
  "code": 200,
  "message": "操作成功",
  "data": { ... },
  "timestamp": "2024-01-01T10:00:00"
}
```

### 3. 分页响应
```json
{
  "content": [...],
  "pageNumber": 0,
  "pageSize": 10,
  "totalElements": 100,
  "totalPages": 10,
  "first": true,
  "last": false
}
```

### 4. 软删除
- 不物理删除数据,使用 `deleted` 字段标记
- 查询时过滤已删除的数据
- 保留数据完整性,可恢复

## 数据流向

### 创建 Todo 的数据流:
```
前端 → Controller.createTodo(CreateDTO) 
     → Service.createTodo(CreateDTO)
     → 转换为 Entity
     → Repository.save(Entity)
     → 数据库持久化
     → Entity 转换为 ResponseDTO
     → 返回给前端
```

### 查询 Todo 列表的数据流:
```
前端 → Controller.getTodoList(参数)
     → Service.getTodoList(Pageable)
     → Repository.findAllNotDeleted(Pageable)
     → 查询数据库
     → Page<Entity> 转换为 Page<ResponseDTO>
     → 包装为 PageResponse
     → 返回给前端
```

## 最佳实践

### 1. 参数校验
```java
@NotBlank(message = "标题不能为空")
@Size(max = 200, message = "标题长度不能超过200个字符")
private String title;
```

### 2. 日志记录
```java
log.info("创建 Todo: {}", createDTO.getTitle());
log.error("查询失败: {}", ex.getMessage());
```

### 3. 事务管理
```java
@Transactional  // 方法级别事务
public void updateTodo(Long id, TodoUpdateDTO dto) {
    // 数据库操作会在一个事务中执行
}
```

### 4. 异常处理
```java
throw new ResourceNotFoundException("Todo", "id", id);
// 会被 GlobalExceptionHandler 捕获并返回友好的错误信息
```

### 5. 依赖注入
```java
@RequiredArgsConstructor  // Lombok 生成构造器注入
public class TodoController {
    private final TodoService todoService;  // 自动注入
}
```

## 扩展点

### 1. 添加缓存
```java
@Cacheable("todos")
public TodoResponseDTO getTodoById(Long id) {
    // ...
}
```

### 2. 添加权限控制
```java
@PreAuthorize("hasRole('ADMIN')")
public void deleteTodo(Long id) {
    // ...
}
```

### 3. 添加审计日志
```java
@EntityListeners(AuditingEntityListener.class)
public class Todo {
    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
}
```

### 4. 添加数据验证器
```java
public class TodoValidator {
    public void validate(TodoCreateDTO dto) {
        // 自定义复杂验证逻辑
    }
}
```
