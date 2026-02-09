package com.example.todolist.dto;

import com.example.todolist.entity.Todo;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Todo 响应 DTO
 * 
 * @author Example
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Todo 响应对象")
public class TodoResponseDTO {

    @Schema(description = "任务ID", example = "1")
    private Long id;

    @Schema(description = "任务标题", example = "完成项目文档")
    private String title;

    @Schema(description = "任务描述", example = "编写完整的技术文档")
    private String description;

    @Schema(description = "任务状态", example = "PENDING")
    private Todo.TodoStatus status;

    @Schema(description = "状态描述", example = "待办")
    private String statusDescription;

    @Schema(description = "优先级", example = "HIGH")
    private Todo.Priority priority;

    @Schema(description = "优先级描述", example = "高")
    private String priorityDescription;

    @Schema(description = "截止时间", example = "2024-12-31T23:59:59")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dueDate;

    @Schema(description = "创建时间", example = "2024-01-01T10:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间", example = "2024-01-02T15:30:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    /**
     * 从实体转换为 DTO
     */
    public static TodoResponseDTO fromEntity(Todo todo) {
        return TodoResponseDTO.builder()
                .id(todo.getId())
                .title(todo.getTitle())
                .description(todo.getDescription())
                .status(todo.getStatus())
                .statusDescription(todo.getStatus().getDescription())
                .priority(todo.getPriority())
                .priorityDescription(todo.getPriority().getDescription())
                .dueDate(todo.getDueDate())
                .createdAt(todo.getCreatedAt())
                .updatedAt(todo.getUpdatedAt())
                .build();
    }
}
