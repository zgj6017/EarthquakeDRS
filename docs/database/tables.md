# 数据库表结构设计

## 说明

本文档展示的是完整的 MySQL 数据库设计。

在当前实现中，为了避免使用保留字 `user`，并考虑 H2 数据库兼容性，实际使用的表名有以下调整：

| 设计文档表名 | 实际表名 | 说明 |
|------------|---------|------|
| `user` | `dr_user` | 避免使用保留字 |
| `disaster_scenario` | `dr_disaster_scenario` | 统一前缀 |
| `emergency_task` | `dr_emergency_task` | 统一前缀 |
| `backup_set` | `dr_backup_set` | 统一前缀 |

实际表创建语句参考：`backend/src/main/java/com/zhilian/backend/config/DataInitializer.java`

---

### 0. 用户表 `user` 

```
CREATE TABLE `user` (
    `user_id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码(MD5加密)',
    `real_name` VARCHAR(50) COMMENT '真实姓名',
    `email` VARCHAR(100) COMMENT '邮箱',
    `phone` VARCHAR(20) COMMENT '手机号',
    `role` ENUM('admin', 'responder') NOT NULL DEFAULT 'responder' COMMENT '角色:admin-管理员,responder-应急响应人员',
    `status` TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';
```

-- 初始化默认管理员用户(密码: admin123)
INSERT INTO `user` (`username`, `password`, `real_name`, `role`, `status`) 
VALUES ('admin', '0192023a7bbd73250516f069df18b500', '系统管理员', 'admin', 1);


### 1. 灾情模拟场景表 `disaster_scenario`

```
CREATE TABLE `disaster_scenario` (
    `scenario_id` INT PRIMARY KEY AUTO_INCREMENT COMMENT '场景ID',
    `scenario_name` VARCHAR(100) NOT NULL COMMENT '场景名称',
    `earthquake_magnitude` DECIMAL(3,1) COMMENT '模拟震级',
    `epicenter_distance_km` INT COMMENT '距数据中心距离(km)',
    `aftershock_count` INT DEFAULT 0 COMMENT '余震次数',
    `has_rainfall` BOOLEAN DEFAULT FALSE COMMENT '是否叠加暴雨',
    `rainfall_mm` INT COMMENT '模拟降雨量(mm)',
    `power_outage_simulated` BOOLEAN DEFAULT FALSE COMMENT '是否模拟断电',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `created_by` BIGINT COMMENT '创建人ID',
    FOREIGN KEY (`created_by`) REFERENCES `user`(`user_id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='灾情模拟场景表';
```



### 2. 灾备配置表 `dr_configuration`

```
CREATE TABLE `dr_configuration` (
    `config_id` INT PRIMARY KEY AUTO_INCREMENT COMMENT '配置ID',
    `cluster_name` VARCHAR(50) NOT NULL COMMENT '集群名称',
    `primary_host` VARCHAR(100) NOT NULL COMMENT '主库地址',
    `primary_port` INT NOT NULL COMMENT '主库端口',
    `standby_host` VARCHAR(100) NOT NULL COMMENT '备库地址',
    `standby_port` INT NOT NULL COMMENT '备库端口',
    `replication_mode` ENUM('sync', 'async') DEFAULT 'async' COMMENT '同步模式',
    `auto_failover_enabled` BOOLEAN DEFAULT FALSE COMMENT '是否启用自动切换',
    `heartbeat_interval_sec` INT DEFAULT 5 COMMENT '心跳间隔(秒)',
    `failover_threshold_sec` INT DEFAULT 30 COMMENT '故障判定阈值(秒)',
    `last_health_check` DATETIME COMMENT '最后健康检查时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='灾备配置表';
```



### 3. 灾备演练记录表 `dr_drill_record`

```
CREATE TABLE `dr_drill_record` (
    `drill_id` INT PRIMARY KEY AUTO_INCREMENT COMMENT '演练ID',
    `scenario_id` INT NOT NULL COMMENT '关联场景ID',
    `config_id` INT NOT NULL COMMENT '关联配置ID',
    `drill_name` VARCHAR(100) NOT NULL COMMENT '演练名称',
    `drill_start_time` DATETIME NOT NULL COMMENT '演练开始时间',
    `drill_end_time` DATETIME COMMENT '演练结束时间',
    `rto_target_sec` INT NOT NULL COMMENT 'RTO目标值(秒)',
    `rto_actual_sec` INT COMMENT 'RTO实际值(秒)',
    `rpo_target_min` INT NOT NULL COMMENT 'RPO目标值(分钟)',
    `rpo_actual_min` INT COMMENT 'RPO实际值(分钟)',
    `is_auto_failover` BOOLEAN DEFAULT FALSE COMMENT '是否自动切换',
    `switchover_duration_sec` INT COMMENT '主备切换耗时(秒)',
    `data_loss_bytes` BIGINT DEFAULT 0 COMMENT '数据丢失量(字节)',
    `drill_score` INT COMMENT '演练综合评分(0-100)',
    `drill_status` ENUM('pending', 'running', 'success', 'failed') DEFAULT 'pending' COMMENT '演练状态',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (`scenario_id`) REFERENCES `disaster_scenario`(`scenario_id`) ON DELETE RESTRICT,
    FOREIGN KEY (`config_id`) REFERENCES `dr_configuration`(`config_id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='灾备演练记录表';
```



### 4. 灾备监控指标表 `dr_metrics`

```
CREATE TABLE `dr_metrics` (
    `metric_id` INT PRIMARY KEY AUTO_INCREMENT COMMENT '指标ID',
    `config_id` INT NOT NULL COMMENT '关联配置ID',
    `collection_time` DATETIME NOT NULL COMMENT '采集时间',
    `primary_lsn` VARCHAR(50) COMMENT '主库LSN',
    `standby_lsn` VARCHAR(50) COMMENT '备库LSN',
    `replication_lag_bytes` BIGINT DEFAULT 0 COMMENT '复制延迟(字节)',
    `replication_lag_sec` DECIMAL(8,2) DEFAULT 0 COMMENT '复制延迟(秒)',
    `is_primary_alive` BOOLEAN DEFAULT TRUE COMMENT '主库存活',
    `is_standby_alive` BOOLEAN DEFAULT TRUE COMMENT '备库存活',
    `last_heartbeat` DATETIME COMMENT '最后心跳时间',
    FOREIGN KEY (`config_id`) REFERENCES `dr_configuration`(`config_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='灾备监控指标表';
```



### 5. 应急任务表 `emergency_task`

```
CREATE TABLE `emergency_task` (
    `task_id` INT PRIMARY KEY AUTO_INCREMENT COMMENT '任务ID',
    `drill_id` INT NOT NULL COMMENT '关联演练ID',
    `task_type` ENUM('data_check', 'failover', 'disaster_report', 'user_notify') NOT NULL COMMENT '任务类型',
    `assigned_to` BIGINT NOT NULL COMMENT '指派人员ID',
    `assigned_at` DATETIME NOT NULL COMMENT '指派时间',
    `completed_at` DATETIME COMMENT '完成时间',
    `response_time_sec` INT COMMENT '响应耗时(秒)',
    `task_status` ENUM('pending', 'processing', 'completed', 'timeout') DEFAULT 'pending' COMMENT '任务状态',
    `task_result` TEXT COMMENT '处理结果',
    FOREIGN KEY (`drill_id`) REFERENCES `dr_drill_record`(`drill_id`) ON DELETE CASCADE,
    FOREIGN KEY (`assigned_to`) REFERENCES `user`(`user_id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='应急任务表';
```



### 6. 备份集表 `backup_set`

```
CREATE TABLE `backup_set` (
    `backup_id` INT PRIMARY KEY AUTO_INCREMENT COMMENT '备份ID',
    `config_id` INT NOT NULL COMMENT '关联配置ID',
    `backup_type` ENUM('full', 'incremental', 'log') NOT NULL COMMENT '备份类型',
    `backup_time` DATETIME NOT NULL COMMENT '备份时间',
    `backup_size_bytes` BIGINT COMMENT '备份大小(字节)',
    `backup_path` VARCHAR(255) NOT NULL COMMENT '存储路径',
    `is_offsite` BOOLEAN DEFAULT FALSE COMMENT '是否异地存储',
    `offsite_location` VARCHAR(50) COMMENT '异地位置',
    `retention_days` INT DEFAULT 30 COMMENT '保留天数',
    `integrity_check_passed` BOOLEAN DEFAULT FALSE COMMENT '完整性校验',
    FOREIGN KEY (`config_id`) REFERENCES `dr_configuration`(`config_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='备份集表';
```



### 7. 灾备能力评分表 `dr_capability_score`

```
CREATE TABLE `dr_capability_score` (
    `score_id` INT PRIMARY KEY AUTO_INCREMENT COMMENT '评分ID',
    `drill_id` INT NOT NULL COMMENT '关联演练ID',
    `scoring_date` DATE NOT NULL COMMENT '评分日期',
    `rto_compliance_rate` DECIMAL(5,2) COMMENT 'RTO达标率(%)',
    `rpo_compliance_rate` DECIMAL(5,2) COMMENT 'RPO达标率(%)',
    `drill_frequency_month` INT DEFAULT 0 COMMENT '月演练次数',
    `avg_switchover_time_sec` DECIMAL(8,2) COMMENT '平均切换耗时(秒)',
    `backup_coverage_rate` DECIMAL(5,2) COMMENT '备份覆盖率(%)',
    `offsite_backup_ratio` DECIMAL(5,2) COMMENT '异地备份比例(%)',
    `total_score` INT COMMENT '综合总分(0-100)',
    `grade` CHAR(1) COMMENT '等级(A/B/C/D)',
    FOREIGN KEY (`drill_id`) REFERENCES `dr_drill_record`(`drill_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='灾备能力评分表';
```

---

## H2 数据库实现说明

### 数据初始化

当前项目使用 H2 内存数据库作为开发环境，所有表的创建和初始化通过以下文件自动执行：

`backend/src/main/java/com/zhilian/backend/config/DataInitializer.java`

### 初始化数据

系统启动时会自动创建以下初始化数据：

1. **用户数据**
   - 管理员：admin / admin (密码MD5加密)
   - 应急响应人员：zhangsan / admin
   - 应急响应人员：lisi / admin

2. **灾情场景数据**
   - 柳州5.2级地震+暴雨复合灾害
   - 强震6.0级+断电场景

3. **灾备配置数据**
   - 核心交易系统
   - 用户中心数据库
   - 订单数据库集群

4. **演练记录数据**
   - 已完成的演练示例，包含 RTO/RPO 数据

5. **备份集数据**
   - 示例备份记录

6. **能力评分数据**
   - 演练评分记录

### 字段调整说明

为了适应 H2 数据库，部分字段类型有所调整：

- `ENUM` 类型使用 `VARCHAR` 替代
- `BIGINT` 保持不变
- `DATETIME` 使用 `TIMESTAMP`
- `BOOLEAN` 使用 `BOOLEAN` 或 `BIT`

### 从 H2 迁移到 MySQL

如需迁移到 MySQL 生产环境：

1. 修改 `application.properties` 中的数据源配置
2. 使用本文档中的 DDL 语句在 MySQL 中建表
3. 调整实体类中的 `@TableName` 注解（如需要）
4. 重新编译和部署
