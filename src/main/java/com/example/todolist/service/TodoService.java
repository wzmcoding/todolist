package com.example.todolist.service;

import com.example.todolist.dto.TodoCreateDTO;
import com.example.todolist.dto.TodoResponseDTO;
import com.example.todolist.dto.TodoUpdateDTO;
import com.example.todolist.entity.Todo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Todo 服务接口
 * 
 * @author Example
 * @since 1.0.0
 */
public interface TodoService {

    /**
     * 创建 Todo
     */
    TodoResponseDTO createTodo(TodoCreateDTO createDTO);

    /**
     * 根据 ID 获取 Todo
     */
    TodoResponseDTO getTodoById(Long id);

    /**
     * 获取 Todo 列表 (分页)
     */
    Page<TodoResponseDTO> getTodoList(Pageable pageable);

    /**
     * 根据状态获取 Todo 列表
     */
    Page<TodoResponseDTO> getTodosByStatus(Todo.TodoStatus status, Pageable pageable);

    /**
     * 根据优先级获取 Todo 列表
     */
    Page<TodoResponseDTO> getTodosByPriority(Todo.Priority priority, Pageable pageable);

    /**
     * 搜索 Todo
     */
    Page<TodoResponseDTO> searchTodos(String keyword, Pageable pageable);

    /**
     * 更新 Todo
     */
    TodoResponseDTO updateTodo(Long id, TodoUpdateDTO updateDTO);

    /**
     * 删除 Todo (软删除)
     */
    void deleteTodo(Long id);

    /**
     * 批量删除 Todo
     */
    void batchDeleteTodos(List<Long> ids);

    /**
     * 获取即将到期的任务
     */
    List<TodoResponseDTO> getUpcomingTodos(Integer days);

    /**
     * 获取已过期的任务
     */
    List<TodoResponseDTO> getOverdueTodos();
}
