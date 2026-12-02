-- =============================================
-- 地震灾备演练与应急管理系统
-- 用户表创建脚本
-- =============================================

-- 用户表 - 如果不存在则创建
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

-- 说明：
-- 1. 用户ID采用自增主键，从1开始
-- 2. 用户名唯一约束，防止重复注册
-- 3. 密码存储为MD5加密值
-- 4. 角色默认为应急响应人员(responder)
-- 5. 状态默认为启用(1)

-- 创建索引（可选，根据查询需求）
-- CREATE INDEX idx_user_role ON `user`(`role`);
-- CREATE INDEX idx_user_status ON `user`(`status`);

-- 检查是否需要添加外键约束（如果字段已存在）
-- 注意：需确保 disaster_scenario 和 emergency_task 表已存在
-- ALTER TABLE `disaster_scenario` ADD CONSTRAINT `fk_scenario_created_by` FOREIGN KEY (`created_by`) REFERENCES `user` (`user_id`) ON DELETE SET NULL;
-- ALTER TABLE `emergency_task` ADD CONSTRAINT `fk_task_assigned_to` FOREIGN KEY (`assigned_to`) REFERENCES `user` (`user_id`) ON DELETE RESTRICT;
