package com.example.todolist.controller;

import com.example.todolist.dto.TodoCreateDTO;
import com.example.todolist.dto.TodoUpdateDTO;
import com.example.todolist.entity.Todo;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * TodoController 测试类
 * 
 * @author Example
 * @since 1.0.0
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TodoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testCreateTodo() throws Exception {
        TodoCreateDTO createDTO = TodoCreateDTO.builder()
                .title("测试任务")
                .description("这是一个测试任务")
                .priority(Todo.Priority.HIGH)
                .dueDate(LocalDateTime.now().plusDays(7))
                .build();

        mockMvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.title").value("测试任务"));
    }

    @Test
    void testGetTodoList() throws Exception {
        mockMvc.perform(get("/api/todos")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.content").isArray());
    }

    @Test
    void testGetTodoById() throws Exception {
        // 先创建一个Todo
        TodoCreateDTO createDTO = TodoCreateDTO.builder()
                .title("测试查询")
                .priority(Todo.Priority.MEDIUM)
                .build();

        String response = mockMvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andReturn()
                .getResponse()
                .getContentAsString();

        // 这里需要解析response获取ID,简化示例
        // 实际项目中可以使用JsonPath或ObjectMapper解析
    }

    @Test
    void testUpdateTodo() throws Exception {
        TodoUpdateDTO updateDTO = TodoUpdateDTO.builder()
                .title("更新后的标题")
                .status(Todo.TodoStatus.IN_PROGRESS)
                .build();

        // 假设ID为1存在
        mockMvc.perform(put("/api/todos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testDeleteTodo() throws Exception {
        // 假设ID为1存在
        mockMvc.perform(delete("/api/todos/1"))
                .andExpect(status().isNoContent())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testGetUpcomingTodos() throws Exception {
        mockMvc.perform(get("/api/todos/upcoming")
                        .param("days", "7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void testGetOverdueTodos() throws Exception {
        mockMvc.perform(get("/api/todos/overdue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }
}
