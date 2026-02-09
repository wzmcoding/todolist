package com.example.todolist.controller;

import com.example.todolist.common.ApiResponse;
import com.example.todolist.common.PageResponse;
import com.example.todolist.dto.TodoCreateDTO;
import com.example.todolist.dto.TodoResponseDTO;
import com.example.todolist.dto.TodoUpdateDTO;
import com.example.todolist.entity.Todo;
import com.example.todolist.service.TodoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Todo 控制器
 * 
 * @author Example
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/todos")
@RequiredArgsConstructor
@Tag(name = "Todo管理", description = "TodoList CRUD 接口")
public class TodoController {

    private final TodoService todoService;

    /**
     * 创建 Todo
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "创建Todo", description = "创建一个新的Todo任务")
    public ApiResponse<TodoResponseDTO> createTodo(
            @Valid @RequestBody TodoCreateDTO createDTO) {
        log.info("接收创建 Todo 请求: {}", createDTO);
        TodoResponseDTO response = todoService.createTodo(createDTO);
        return ApiResponse.success("创建成功", response);
    }

    /**
     * 获取 Todo 详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取Todo详情", description = "根据ID获取Todo详细信息")
    public ApiResponse<TodoResponseDTO> getTodoById(
            @Parameter(description = "Todo ID", required = true)
            @PathVariable Long id) {
        log.info("接收查询 Todo 请求, ID: {}", id);
        TodoResponseDTO response = todoService.getTodoById(id);
        return ApiResponse.success(response);
    }

    /**
     * 获取 Todo 列表 (支持分页和筛选)
     */
    @GetMapping
    @Operation(summary = "获取Todo列表", description = "获取Todo列表,支持分页、排序和筛选")
    public ApiResponse<PageResponse<TodoResponseDTO>> getTodoList(
            @Parameter(description = "页码 (从0开始)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            
            @Parameter(description = "每页大小", example = "10")
            @RequestParam(defaultValue = "10") int size,
            
            @Parameter(description = "排序字段", example = "createdAt")
            @RequestParam(defaultValue = "createdAt") String sortBy,
            
            @Parameter(description = "排序方向 (ASC/DESC)", example = "DESC")
            @RequestParam(defaultValue = "DESC") String direction,
            
            @Parameter(description = "状态筛选", example = "PENDING")
            @RequestParam(required = false) Todo.TodoStatus status,
            
            @Parameter(description = "优先级筛选", example = "HIGH")
            @RequestParam(required = false) Todo.Priority priority,
            
            @Parameter(description = "搜索关键词", example = "项目")
            @RequestParam(required = false) String keyword) {
        
        log.info("接收查询 Todo 列表请求, page: {}, size: {}, status: {}, priority: {}, keyword: {}", 
                page, size, status, priority, keyword);

        // 创建分页和排序对象
        Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<TodoResponseDTO> todoPage;

        // 根据不同条件查询
        if (keyword != null && !keyword.trim().isEmpty()) {
            todoPage = todoService.searchTodos(keyword, pageable);
        } else if (status != null && priority != null) {
            // 这里为了简化,如果两个都有,优先按状态查询
            todoPage = todoService.getTodosByStatus(status, pageable);
        } else if (status != null) {
            todoPage = todoService.getTodosByStatus(status, pageable);
        } else if (priority != null) {
            todoPage = todoService.getTodosByPriority(priority, pageable);
        } else {
            todoPage = todoService.getTodoList(pageable);
        }

        PageResponse<TodoResponseDTO> pageResponse = PageResponse.fromPage(todoPage);
        return ApiResponse.success(pageResponse);
    }

    /**
     * 更新 Todo
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新Todo", description = "更新指定ID的Todo信息")
    public ApiResponse<TodoResponseDTO> updateTodo(
            @Parameter(description = "Todo ID", required = true)
            @PathVariable Long id,
            @Valid @RequestBody TodoUpdateDTO updateDTO) {
        log.info("接收更新 Todo 请求, ID: {}, 数据: {}", id, updateDTO);
        TodoResponseDTO response = todoService.updateTodo(id, updateDTO);
        return ApiResponse.success("更新成功", response);
    }

    /**
     * 删除 Todo
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "删除Todo", description = "删除指定ID的Todo (软删除)")
    public ApiResponse<Void> deleteTodo(
            @Parameter(description = "Todo ID", required = true)
            @PathVariable Long id) {
        log.info("接收删除 Todo 请求, ID: {}", id);
        todoService.deleteTodo(id);
        return ApiResponse.success("删除成功", null);
    }

    /**
     * 批量删除 Todo
     */
    @DeleteMapping("/batch")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "批量删除Todo", description = "批量删除多个Todo")
    public ApiResponse<Void> batchDeleteTodos(
            @Parameter(description = "Todo ID列表", required = true)
            @RequestBody List<Long> ids) {
        log.info("接收批量删除 Todo 请求, IDs: {}", ids);
        todoService.batchDeleteTodos(ids);
        return ApiResponse.success("批量删除成功", null);
    }

    /**
     * 获取即将到期的任务
     */
    @GetMapping("/upcoming")
    @Operation(summary = "获取即将到期的任务", description = "获取未来N天内到期的任务")
    public ApiResponse<List<TodoResponseDTO>> getUpcomingTodos(
            @Parameter(description = "未来天数", example = "7")
            @RequestParam(defaultValue = "7") Integer days) {
        log.info("接收查询即将到期任务请求, days: {}", days);
        List<TodoResponseDTO> response = todoService.getUpcomingTodos(days);
        return ApiResponse.success(response);
    }

    /**
     * 获取已过期的任务
     */
    @GetMapping("/overdue")
    @Operation(summary = "获取已过期的任务", description = "获取所有已过期但未完成的任务")
    public ApiResponse<List<TodoResponseDTO>> getOverdueTodos() {
        log.info("接收查询已过期任务请求");
        List<TodoResponseDTO> response = todoService.getOverdueTodos();
        return ApiResponse.success(response);
    }
}
