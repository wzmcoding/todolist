package com.example.todolist.repository;

import com.example.todolist.entity.Todo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Todo 数据访问接口
 * 
 * @author Example
 * @since 1.0.0
 */
@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {

    /**
     * 查找未删除的 Todo (排除软删除的数据)
     */
    @Query("SELECT t FROM Todo t WHERE t.id = :id AND t.deleted = false")
    Optional<Todo> findByIdAndNotDeleted(@Param("id") Long id);

    /**
     * 查找所有未删除的 Todo
     */
    @Query("SELECT t FROM Todo t WHERE t.deleted = false")
    Page<Todo> findAllNotDeleted(Pageable pageable);

    /**
     * 根据状态查找 Todo
     */
    @Query("SELECT t FROM Todo t WHERE t.status = :status AND t.deleted = false")
    Page<Todo> findByStatus(@Param("status") Todo.TodoStatus status, Pageable pageable);

    /**
     * 根据优先级查找 Todo
     */
    @Query("SELECT t FROM Todo t WHERE t.priority = :priority AND t.deleted = false")
    Page<Todo> findByPriority(@Param("priority") Todo.Priority priority, Pageable pageable);

    /**
     * 根据状态和优先级查找 Todo
     */
    @Query("SELECT t FROM Todo t WHERE t.status = :status AND t.priority = :priority AND t.deleted = false")
    Page<Todo> findByStatusAndPriority(
            @Param("status") Todo.TodoStatus status,
            @Param("priority") Todo.Priority priority,
            Pageable pageable
    );

    /**
     * 模糊搜索标题或描述
     */
    @Query("SELECT t FROM Todo t WHERE (t.title LIKE %:keyword% OR t.description LIKE %:keyword%) AND t.deleted = false")
    Page<Todo> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 查找即将到期的任务 (未来 N 天内)
     */
    @Query("SELECT t FROM Todo t WHERE t.dueDate BETWEEN :start AND :end AND t.status != 'COMPLETED' AND t.deleted = false")
    List<Todo> findUpcomingTodos(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    /**
     * 查找已过期的任务
     */
    @Query("SELECT t FROM Todo t WHERE t.dueDate < :now AND t.status != 'COMPLETED' AND t.deleted = false")
    List<Todo> findOverdueTodos(@Param("now") LocalDateTime now);

    /**
     * 统计各状态的任务数量
     */
    @Query("SELECT t.status, COUNT(t) FROM Todo t WHERE t.deleted = false GROUP BY t.status")
    List<Object[]> countByStatus();

    /**
     * 统计各优先级的任务数量
     */
    @Query("SELECT t.priority, COUNT(t) FROM Todo t WHERE t.deleted = false GROUP BY t.priority")
    List<Object[]> countByPriority();
}
