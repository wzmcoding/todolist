package com.example.todolist.dto;

import com.example.todolist.entity.Todo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 创建 Todo 请求 DTO
 * 
 * @author Example
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "创建 Todo 请求对象")
public class TodoCreateDTO {

    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题长度不能超过200个字符")
    @Schema(description = "任务标题", example = "完成项目文档")
    private String title;

    @Size(max = 5000, message = "描述长度不能超过5000个字符")
    @Schema(description = "任务描述", example = "编写完整的技术文档和用户手册")
    private String description;

    @NotNull(message = "优先级不能为空")
    @Schema(description = "优先级", example = "HIGH")
    private Todo.Priority priority;

    @Schema(description = "截止时间", example = "2024-12-31T23:59:59")
    private LocalDateTime dueDate;
}
