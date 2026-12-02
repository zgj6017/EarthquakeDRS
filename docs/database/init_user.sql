-- =============================================
-- 地震灾备演练与应急管理系统
-- 用户表初始化脚本
-- =============================================

-- 注意：执行此脚本前需确保 user 表已创建

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
  `user_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(255) NOT NULL COMMENT '密码(MD5加密)',
  `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `role` ENUM('admin', 'responder') NOT NULL DEFAULT 'responder' COMMENT '角色:admin-管理员,responder-应急响应人员',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 初始化默认管理员用户 (密码: admin123)
-- MD5('admin123') = 0192023a7bbd73250516f069df18b500
INSERT INTO `user` (`username`, `password`, `real_name`, `email`, `phone`, `role`, `status`) 
VALUES ('admin', '0192023a7bbd73250516f069df18b500', '系统管理员', 'admin@example.com', '13800138000', 'admin', 1)
ON DUPLICATE KEY UPDATE `updated_at` = CURRENT_TIMESTAMP;

-- 初始化一些测试用户（应急响应人员）
-- 密码均为: admin123
INSERT INTO `user` (`username`, `password`, `real_name`, `email`, `phone`, `role`, `status`) VALUES 
('zhangsan', '0192023a7bbd73250516f069df18b500', '张三', 'zhangsan@example.com', '13800138001', 'responder', 1),
('lisi', '0192023a7bbd73250516f069df18b500', '李四', 'lisi@example.com', '13800138002', 'responder', 1),
('wangwu', '0192023a7bbd73250516f069df18b500', '王五', 'wangwu@example.com', '13800138003', 'responder', 1)
ON DUPLICATE KEY UPDATE `updated_at` = CURRENT_TIMESTAMP;

-- 为已存在的表添加外键约束（如果表已创建）
-- ALTER TABLE `disaster_scenario` 
-- MODIFY COLUMN `created_by` BIGINT DEFAULT NULL COMMENT '创建人ID',
-- ADD CONSTRAINT `fk_scenario_created_by` FOREIGN KEY (`created_by`) REFERENCES `user` (`user_id`) ON DELETE SET NULL;

-- ALTER TABLE `emergency_task` 
-- MODIFY COLUMN `assigned_to` BIGINT NOT NULL COMMENT '指派人员ID',
-- ADD CONSTRAINT `fk_task_assigned_to` FOREIGN KEY (`assigned_to`) REFERENCES `user` (`user_id`) ON DELETE RESTRICT;

-- 执行结果提示
-- 查询插入/更新的记录数：
-- SELECT ROW_COUNT();
