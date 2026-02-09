-- ============================================
-- TodoList MySQL 数据库初始化脚本
-- ============================================

-- 1. 创建数据库
DROP DATABASE IF EXISTS todolist;
CREATE DATABASE todolist 
    CHARACTER SET utf8mb4 
    COLLATE utf8mb4_unicode_ci;

-- 2. 使用数据库
USE todolist;

-- 3. 创建 todos 表
CREATE TABLE todos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    title VARCHAR(200) NOT NULL COMMENT '任务标题',
    description TEXT COMMENT '任务描述',
    status VARCHAR(20) NOT NULL COMMENT '任务状态: PENDING, IN_PROGRESS, COMPLETED, CANCELLED',
    priority VARCHAR(20) NOT NULL COMMENT '优先级: LOW, MEDIUM, HIGH, URGENT',
    due_date DATETIME COMMENT '截止时间',
    deleted BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否已删除(软删除)',
    created_at DATETIME NOT NULL COMMENT '创建时间',
    updated_at DATETIME COMMENT '更新时间',
    INDEX idx_status (status),
    INDEX idx_priority (priority),
    INDEX idx_deleted (deleted),
    INDEX idx_due_date (due_date),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='待办事项表';

-- 4. 插入测试数据
INSERT INTO todos (title, description, status, priority, due_date, deleted, created_at, updated_at) VALUES
('完成项目文档', '编写技术文档和用户手册', 'PENDING', 'HIGH', DATE_ADD(NOW(), INTERVAL 7 DAY), FALSE, NOW(), NOW()),
('代码审查', '审查团队成员提交的代码', 'IN_PROGRESS', 'MEDIUM', DATE_ADD(NOW(), INTERVAL 3 DAY), FALSE, NOW(), NOW()),
('部署到生产环境', '将新版本部署到生产服务器', 'PENDING', 'URGENT', DATE_ADD(NOW(), INTERVAL 1 DAY), FALSE, NOW(), NOW()),
('周会准备', '准备下周的团队会议材料', 'PENDING', 'LOW', DATE_ADD(NOW(), INTERVAL 5 DAY), FALSE, NOW(), NOW()),
('修复登录Bug', '解决用户登录失败的问题', 'COMPLETED', 'HIGH', DATE_SUB(NOW(), INTERVAL 2 DAY), FALSE, DATE_SUB(NOW(), INTERVAL 5 DAY), NOW());

-- 5. 查询验证
SELECT * FROM todos WHERE deleted = FALSE;

-- ============================================
-- 数据库用户管理 (可选)
-- ============================================

-- 创建专用用户 (生产环境推荐)
-- CREATE USER 'todolist_user'@'localhost' IDENTIFIED BY 'your_strong_password';
-- GRANT ALL PRIVILEGES ON todolist.* TO 'todolist_user'@'localhost';
-- FLUSH PRIVILEGES;

-- 如果需要远程访问
-- CREATE USER 'todolist_user'@'%' IDENTIFIED BY 'your_strong_password';
-- GRANT ALL PRIVILEGES ON todolist.* TO 'todolist_user'@'%';
-- FLUSH PRIVILEGES;
