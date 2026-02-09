package com.example.todolist.service.impl;

import com.example.todolist.dto.TodoCreateDTO;
import com.example.todolist.dto.TodoResponseDTO;
import com.example.todolist.dto.TodoUpdateDTO;
import com.example.todolist.entity.Todo;
import com.example.todolist.exception.ResourceNotFoundException;
import com.example.todolist.repository.TodoRepository;
import com.example.todolist.service.TodoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Todo 服务实现类
 * 
 * @author Example
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TodoServiceImpl implements TodoService {

    private final TodoRepository todoRepository;

    @Override
    @Transactional
    public TodoResponseDTO createTodo(TodoCreateDTO createDTO) {
        log.info("创建 Todo: {}", createDTO.getTitle());

        Todo todo = Todo.builder()
                .title(createDTO.getTitle())
                .description(createDTO.getDescription())
                .status(Todo.TodoStatus.PENDING) // 默认状态为待办
                .priority(createDTO.getPriority())
                .dueDate(createDTO.getDueDate())
                .deleted(false)
                .build();

        Todo savedTodo = todoRepository.save(todo);
        log.info("Todo 创建成功, ID: {}", savedTodo.getId());

        return TodoResponseDTO.fromEntity(savedTodo);
    }

    @Override
    public TodoResponseDTO getTodoById(Long id) {
        log.info("查询 Todo, ID: {}", id);

        Todo todo = todoRepository.findByIdAndNotDeleted(id)
                .orElseThrow(() -> new ResourceNotFoundException("Todo", "id", id));

        return TodoResponseDTO.fromEntity(todo);
    }

    @Override
    public Page<TodoResponseDTO> getTodoList(Pageable pageable) {
        log.info("查询 Todo 列表, 页码: {}, 每页大小: {}", pageable.getPageNumber(), pageable.getPageSize());

        Page<Todo> todoPage = todoRepository.findAllNotDeleted(pageable);
        return todoPage.map(TodoResponseDTO::fromEntity);
    }

    @Override
    public Page<TodoResponseDTO> getTodosByStatus(Todo.TodoStatus status, Pageable pageable) {
        log.info("按状态查询 Todo 列表, 状态: {}", status);

        Page<Todo> todoPage = todoRepository.findByStatus(status, pageable);
        return todoPage.map(TodoResponseDTO::fromEntity);
    }

    @Override
    public Page<TodoResponseDTO> getTodosByPriority(Todo.Priority priority, Pageable pageable) {
        log.info("按优先级查询 Todo 列表, 优先级: {}", priority);

        Page<Todo> todoPage = todoRepository.findByPriority(priority, pageable);
        return todoPage.map(TodoResponseDTO::fromEntity);
    }

    @Override
    public Page<TodoResponseDTO> searchTodos(String keyword, Pageable pageable) {
        log.info("搜索 Todo, 关键词: {}", keyword);

        Page<Todo> todoPage = todoRepository.searchByKeyword(keyword, pageable);
        return todoPage.map(TodoResponseDTO::fromEntity);
    }

    @Override
    @Transactional
    public TodoResponseDTO updateTodo(Long id, TodoUpdateDTO updateDTO) {
        log.info("更新 Todo, ID: {}", id);

        Todo todo = todoRepository.findByIdAndNotDeleted(id)
                .orElseThrow(() -> new ResourceNotFoundException("Todo", "id", id));

        // 只更新非 null 的字段
        if (updateDTO.getTitle() != null) {
            todo.setTitle(updateDTO.getTitle());
        }
        if (updateDTO.getDescription() != null) {
            todo.setDescription(updateDTO.getDescription());
        }
        if (updateDTO.getStatus() != null) {
            todo.setStatus(updateDTO.getStatus());
        }
        if (updateDTO.getPriority() != null) {
            todo.setPriority(updateDTO.getPriority());
        }
        if (updateDTO.getDueDate() != null) {
            todo.setDueDate(updateDTO.getDueDate());
        }

        Todo updatedTodo = todoRepository.save(todo);
        log.info("Todo 更新成功, ID: {}", updatedTodo.getId());

        return TodoResponseDTO.fromEntity(updatedTodo);
    }

    @Override
    @Transactional
    public void deleteTodo(Long id) {
        log.info("删除 Todo, ID: {}", id);

        Todo todo = todoRepository.findByIdAndNotDeleted(id)
                .orElseThrow(() -> new ResourceNotFoundException("Todo", "id", id));

        // 软删除
        todo.setDeleted(true);
        todoRepository.save(todo);

        log.info("Todo 删除成功, ID: {}", id);
    }

    @Override
    @Transactional
    public void batchDeleteTodos(List<Long> ids) {
        log.info("批量删除 Todo, IDs: {}", ids);

        ids.forEach(this::deleteTodo);

        log.info("批量删除成功, 总数: {}", ids.size());
    }

    @Override
    public List<TodoResponseDTO> getUpcomingTodos(Integer days) {
        log.info("查询即将到期的任务, {} 天内", days);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime end = now.plusDays(days);

        List<Todo> todos = todoRepository.findUpcomingTodos(now, end);
        return todos.stream()
                .map(TodoResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<TodoResponseDTO> getOverdueTodos() {
        log.info("查询已过期的任务");

        List<Todo> todos = todoRepository.findOverdueTodos(LocalDateTime.now());
        return todos.stream()
                .map(TodoResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }
}
