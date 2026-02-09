package com.example.todolist.dto;

import com.example.todolist.entity.Todo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 更新 Todo 请求 DTO
 * 
 * @author Example
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "更新 Todo 请求对象")
public class TodoUpdateDTO {

    @Size(max = 200, message = "标题长度不能超过200个字符")
    @Schema(description = "任务标题", example = "更新后的标题")
    private String title;

    @Size(max = 5000, message = "描述长度不能超过5000个字符")
    @Schema(description = "任务描述", example = "更新后的描述")
    private String description;

    @Schema(description = "任务状态", example = "IN_PROGRESS")
    private Todo.TodoStatus status;

    @Schema(description = "优先级", example = "MEDIUM")
    private Todo.Priority priority;

    @Schema(description = "截止时间", example = "2024-12-31T23:59:59")
    private LocalDateTime dueDate;
}
