package com.example.todolist;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * TodoList 应用启动类
 * 
 * @author Example
 * @since 1.0.0
 */
@SpringBootApplication
@EnableJpaAuditing
public class TodoListApplication {

    public static void main(String[] args) {
        SpringApplication.run(TodoListApplication.class, args);
        System.out.println("TodoList API 启动成功!");
        System.out.println("访问 Swagger 文档: http://localhost:8080/swagger-ui.html");
    }
}
