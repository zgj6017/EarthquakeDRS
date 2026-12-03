package com.zhilian.backend.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.DigestUtils;

import java.time.LocalDateTime;
import java.time.LocalDate;

/**
     * @Author: zgj
     * @Date: 2026/12/1 08:00
     * @Description: 数据初始化组件，在应用启动时创建表结构并初始化基础数据
     **/
@Component
public class DataInitializer implements ApplicationRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * @Author: zgj
     * @Date: 2026/12/1 08:15
     * @Param: args - 应用参数
     * @Return: 无
     * @Description: 应用启动时执行，创建表结构并初始化数据
     **/
    @Override
    public void run(ApplicationArguments args) throws Exception {
        createTables();
        initData();
    }
    
    /**
     * @Author: zgj
     * @Date: 2026/12/1 08:30
     * @Param: 无
     * @Return: 无
     * @Description: 创建所有必要的数据库表
     **/
    private void createTables() {
        try {
            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS dr_user (" +
                    "user_id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                    "username VARCHAR(50) NOT NULL UNIQUE, " +
                    "password VARCHAR(255) NOT NULL, " +
                    "real_name VARCHAR(50), " +
                    "email VARCHAR(100), " +
                    "phone VARCHAR(20), " +
                    "role VARCHAR(20) DEFAULT 'responder', " +
                    "status INT DEFAULT 1, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
            System.out.println("✅ 用户表创建成功");
        } catch (Exception e) {
            System.err.println("⚠️ 用户表创建失败: " + e.getMessage());
        }
        
        try {
            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS dr_disaster_scenario (" +
                    "scenario_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "scenario_name VARCHAR(100) NOT NULL, " +
                    "earthquake_magnitude DECIMAL(3,1) NOT NULL, " +
                    "epicenter_distance_km INT NOT NULL, " +
                    "aftershock_count INT DEFAULT 0, " +
                    "has_rainfall BOOLEAN DEFAULT FALSE, " +
                    "rainfall_mm INT, " +
                    "power_outage_simulated BOOLEAN DEFAULT FALSE, " +
                    "created_by VARCHAR(50), " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
            System.out.println("✅ 灾害场景表创建成功");
        } catch (Exception e) {
            System.err.println("⚠️ 灾害场景表创建失败: " + e.getMessage());
        }
        
        try {
            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS dr_configuration (" +
                    "config_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "cluster_name VARCHAR(100) NOT NULL, " +
                    "primary_host VARCHAR(100) NOT NULL, " +
                    "primary_port INT NOT NULL, " +
                    "standby_host VARCHAR(100) NOT NULL, " +
                    "standby_port INT NOT NULL, " +
                    "replication_mode VARCHAR(20), " +
                    "auto_failover_enabled BOOLEAN DEFAULT FALSE, " +
                    "heartbeat_interval_sec INT, " +
                    "failover_threshold_sec INT, " +
                    "last_health_check TIMESTAMP, " +
                    "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
            System.out.println("✅ 灾备配置表创建成功");
        } catch (Exception e) {
            System.err.println("⚠️ 灾备配置表创建失败: " + e.getMessage());
        }
        
        try {
            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS dr_drill_record (" +
                    "drill_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "scenario_id INT NOT NULL, " +
                    "config_id INT NOT NULL, " +
                    "drill_name VARCHAR(100) NOT NULL, " +
                    "drill_start_time TIMESTAMP NOT NULL, " +
                    "drill_end_time TIMESTAMP, " +
                    "rto_target_sec INT NOT NULL, " +
                    "rto_actual_sec INT, " +
                    "rpo_target_sec INT NOT NULL, " +
                    "rpo_actual_sec INT, " +
                    "is_auto_failover BOOLEAN DEFAULT FALSE, " +
                    "switchover_duration_sec INT, " +
                    "data_loss_bytes BIGINT DEFAULT 0, " +
                    "drill_score INT, " +
                    "drill_status VARCHAR(20) DEFAULT 'pending', " +
                    "assignee VARCHAR(255), " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
            System.out.println("✅ 演练记录表创建成功");
        } catch (Exception e) {
            System.err.println("⚠️ 演练记录表创建失败: " + e.getMessage());
        }
        
        try {
            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS dr_capability_score (" +
                    "score_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "drill_id INT, " +
                    "scoring_date DATE, " +
                    "rto_compliance_rate DECIMAL(5,2), " +
                    "rpo_compliance_rate DECIMAL(5,2), " +
                    "drill_frequency_month INT, " +
                    "avg_switchover_time_sec DECIMAL(10,2), " +
                    "backup_coverage_rate DECIMAL(5,2), " +
                    "offsite_backup_ratio DECIMAL(5,2), " +
                    "total_score INT, " +
                    "grade VARCHAR(2))");
            System.out.println("✅ 能力评分表创建成功");
        } catch (Exception e) {
            System.err.println("⚠️ 能力评分表创建失败: " + e.getMessage());
        }

        try {
            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS dr_metrics (" +
                    "metric_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "config_id INT NOT NULL, " +
                    "collection_time TIMESTAMP, " +
                    "primary_lsn VARCHAR(255), " +
                    "standby_lsn VARCHAR(255), " +
                    "replication_lag_bytes BIGINT, " +
                    "replication_lag_sec DECIMAL(10,2), " +
                    "is_primary_alive BOOLEAN, " +
                    "is_standby_alive BOOLEAN, " +
                    "last_heartbeat TIMESTAMP)");
            System.out.println("✅ 监控指标表创建成功");
        } catch (Exception e) {
            System.err.println("⚠️ 监控指标表创建失败: " + e.getMessage());
        }

        try {
            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS dr_backup_set (" +
                    "backup_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "config_id INT NOT NULL, " +
                    "backup_type VARCHAR(50), " +
                    "backup_time TIMESTAMP, " +
                    "backup_size_bytes BIGINT, " +
                    "backup_path VARCHAR(255), " +
                    "is_offsite BOOLEAN, " +
                    "offsite_location VARCHAR(255), " +
                    "retention_days INT, " +
                    "integrity_check_passed BOOLEAN)");
            System.out.println("✅ 备份集表创建成功");
        } catch (Exception e) {
            System.err.println("⚠️ 备份集表创建失败: " + e.getMessage());
        }

        try {
            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS dr_emergency_task (" +
                    "task_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "drill_id INT NOT NULL, " +
                    "task_type VARCHAR(50), " +
                    "assigned_to VARCHAR(255), " +
                    "assigned_at TIMESTAMP, " +
                    "completed_at TIMESTAMP, " +
                    "response_time_sec INT, " +
                    "task_status VARCHAR(50), " +
                    "task_result VARCHAR(255))");
            System.out.println("✅ 应急任务表创建成功");
        } catch (Exception e) {
            System.err.println("⚠️ 应急任务表创建失败: " + e.getMessage());
        }
    }

    private void initData() {
        initUser();
        initScenarios();
        initConfigs();
        initDrillRecords();
        initScores();
        initMetrics();
        initBackupSets();
    }

    private void initUser() {
        try {
            Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM dr_user WHERE username = 'admin'", Integer.class);
            if (count == null || count == 0) {
                LocalDateTime now = LocalDateTime.now();
                String password = DigestUtils.md5DigestAsHex("admin".getBytes());
                
                jdbcTemplate.update("INSERT INTO dr_user (username, password, real_name, email, phone, role, status, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        "admin", password, "系统管理员", "admin@example.com", "13800138000", "admin", 1, now, now);
                
                String[][] responders = {
                        {"zhangsan", "张三", "zhangsan@example.com", "13800138001"},
                        {"lisi", "李四", "lisi@example.com", "13800138002"},
                        {"wangwu", "王五", "wangwu@example.com", "13800138003"}
                };
                
                for (String[] responder : responders) {
                    jdbcTemplate.update("INSERT INTO dr_user (username, password, real_name, email, phone, role, status, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                            responder[0], password, responder[1], responder[2], responder[3], "responder", 1, now, now);
                }
                System.out.println("✅ 用户数据初始化成功: admin/admin");
            } else {
                System.out.println("ℹ️ 用户数据已存在");
            }
        } catch (Exception e) {
            System.err.println("⚠️ 用户数据初始化失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void initScenarios() {
        try {
            jdbcTemplate.execute("DELETE FROM dr_disaster_scenario");
            
            LocalDateTime now = LocalDateTime.now();
            
            Object[][] scenarios = {
                    {"7.5级地震-近场强震", 7.5, 5, 15, 0, null, 1},
                    {"6.8级地震-中等距离", 6.8, 30, 8, 1, 150, 1},
                    {"6.0级地震-远场", 6.0, 100, 5, 0, null, 0},
                    {"8.0级特大地震", 8.0, 2, 25, 1, 200, 1},
                    {"5.5级地震-轻微震感", 5.5, 200, 3, 0, null, 0},
                    {"7.2级地震-沿海区域", 7.2, 15, 12, 1, 250, 1},
                    {"6.5级地震-山区", 6.5, 50, 6, 0, null, 0},
                    {"5.8级地震-城市区域", 5.8, 80, 4, 1, 80, 1}
            };
            
            for (Object[] scenario : scenarios) {
                jdbcTemplate.update("INSERT INTO dr_disaster_scenario (scenario_name, earthquake_magnitude, epicenter_distance_km, aftershock_count, has_rainfall, rainfall_mm, power_outage_simulated, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                        scenario[0], scenario[1], scenario[2], scenario[3], scenario[4], scenario[5], scenario[6], now);
            }
            System.out.println("✅ 灾情场景数据初始化成功");
        } catch (Exception e) {
            System.err.println("⚠️ 灾情场景数据初始化失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void initConfigs() {
        try {
            jdbcTemplate.execute("DELETE FROM dr_configuration");
            
            LocalDateTime now = LocalDateTime.now();
            
            Object[][] configs = {
                    {"主数据中心集群", "192.168.1.10", 5432, "192.168.2.10", 5432, "async", true, 30, 120},
                    {"备用数据中心集群", "192.168.2.20", 5432, "192.168.3.20", 5432, "sync", true, 30, 90},
                    {"容灾数据中心集群", "192.168.4.10", 3306, "192.168.4.20", 3306, "sync", true, 15, 60},
                    {"异地灾备集群", "10.0.1.10", 5432, "10.0.2.10", 5432, "async", false, 60, 180}
            };
            
            for (Object[] config : configs) {
                jdbcTemplate.update("INSERT INTO dr_configuration (cluster_name, primary_host, primary_port, standby_host, standby_port, replication_mode, auto_failover_enabled, heartbeat_interval_sec, failover_threshold_sec, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        config[0], config[1], config[2], config[3], config[4], config[5], config[6], config[7], config[8], now);
            }
            System.out.println("✅ 配置数据初始化成功");
        } catch (Exception e) {
            System.err.println("⚠️ 配置数据初始化失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void initDrillRecords() {
        try {
            jdbcTemplate.execute("DELETE FROM dr_drill_record");
            
            LocalDateTime now = LocalDateTime.now();
            
            Object[][] drills = {
                    {1, 1, "2026年1月灾备演练", now.minusDays(45), now.minusDays(45).plusHours(2), 20, 18, 20, 15, true, 12, 0L, 95, "success", "zhangsan"},
                    {2, 2, "2026年2月灾备演练", now.minusDays(30), now.minusDays(30).plusHours(3), 20, 22, 20, 18, true, 15, 512L, 90, "success", "lisi"},
                    {3, 1, "2026年3月灾备演练", now.minusDays(15), now.minusDays(15).plusHours(2), 20, 16, 20, 14, true, 10, 0L, 96, "success", "wangwu"},
                    {4, 2, "2026年4月灾备演练", now.minusDays(7), now.minusDays(7).plusHours(4), 20, 25, 20, 22, true, 18, 1024L, 88, "success", "zhangsan"},
                    {5, 3, "2026年5月灾备演练", now.minusDays(3), now.minusDays(3).plusHours(1), 20, 14, 20, 12, true, 8, 0L, 98, "success", "lisi"},
                    {6, 4, "2026年6月灾备演练", now.minusHours(2), null, 20, null, 20, null, false, null, null, null, "pending", "wangwu"}
            };
            
            for (Object[] drill : drills) {
                jdbcTemplate.update("INSERT INTO dr_drill_record (scenario_id, config_id, drill_name, drill_start_time, drill_end_time, rto_target_sec, rto_actual_sec, rpo_target_sec, rpo_actual_sec, is_auto_failover, switchover_duration_sec, data_loss_bytes, drill_score, drill_status, assignee, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        drill[0], drill[1], drill[2], drill[3], drill[4], drill[5], drill[6], drill[7], drill[8], drill[9], drill[10], drill[11], drill[12], drill[13], drill[14], drill[3]);
            }
            System.out.println("✅ 演练记录数据初始化成功");
        } catch (Exception e) {
            System.err.println("⚠️ 演练记录数据初始化失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void initScores() {
        try {
            jdbcTemplate.execute("DELETE FROM dr_capability_score");
            
            LocalDate now = LocalDate.now();
            
            Object[][] scores = {
                    {1, now.minusMonths(5), 92, 98, 1, 130, 95, 90, 92, "A"},
                    {1, now.minusMonths(4), 88, 95, 1, 145, 92, 85, 88, "B"},
                    {1, now.minusMonths(3), 95, 100, 1, 120, 98, 95, 95, "A"},
                    {1, now.minusMonths(2), 91, 97, 1, 135, 96, 92, 91, "A"},
                    {1, now.minusMonths(1), 94, 99, 1, 125, 97, 94, 94, "A"},
                    {1, now, 97, 100, 1, 115, 100, 98, 97, "A"},
                    {2, now.minusMonths(2), 85, 92, 1, 150, 90, 80, 85, "B"},
                    {3, now.minusMonths(1), 93, 98, 1, 128, 96, 93, 93, "A"}
            };
            
            for (Object[] score : scores) {
                jdbcTemplate.update("INSERT INTO dr_capability_score (drill_id, scoring_date, rto_compliance_rate, rpo_compliance_rate, drill_frequency_month, avg_switchover_time_sec, backup_coverage_rate, offsite_backup_ratio, total_score, grade) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        score[0], score[1], score[2], score[3], score[4], score[5], score[6], score[7], score[8], score[9]);
            }
            System.out.println("✅ 能力评分数据初始化成功");
        } catch (Exception e) {
            System.err.println("⚠️ 能力评分数据初始化失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void initMetrics() {
        try {
            jdbcTemplate.execute("DELETE FROM dr_metrics");
            
            LocalDateTime now = LocalDateTime.now();
            
            double[][] clusterLagValues = {
                    {0.8, 0.9, 1.1, 1.3, 1.5, 1.2, 1.0, 0.9, 0.7, 0.8, 1.0, 1.2, 1.4, 1.6, 1.8, 1.5, 1.3, 1.1, 0.9, 0.8, 1.0, 1.2, 1.4, 1.5},
                    {1.2, 1.3, 1.5, 1.7, 2.0, 1.8, 1.6, 1.4, 1.2, 1.0, 1.1, 1.3, 1.5, 1.7, 1.9, 1.6, 1.4, 1.2, 1.0, 0.9, 1.1, 1.3, 1.5, 1.2},
                    {0.3, 0.4, 0.5, 0.6, 0.7, 0.6, 0.5, 0.4, 0.3, 0.2, 0.3, 0.4, 0.5, 0.6, 0.7, 0.6, 0.5, 0.4, 0.3, 0.2, 0.3, 0.4, 0.5, 0.3},
                    {0.5, 0.6, 0.7, 0.9, 1.0, 0.9, 0.8, 0.7, 0.6, 0.5, 0.6, 0.7, 0.8, 1.0, 1.1, 1.0, 0.8, 0.7, 0.6, 0.5, 0.6, 0.7, 0.9, 0.5}
            };
            
            long[] baseLsns = {123456700L, 987654321L, 555555555L, 777777777L};
            
            for (int cluster = 1; cluster <= 4; cluster++) {
                double[] lagValues = clusterLagValues[cluster - 1];
                long baseLsn = baseLsns[cluster - 1];
                
                for (int i = 23; i >= 0; i--) {
                    LocalDateTime time = now.minusHours(i);
                    int idx = 23 - i;
                    double lag = lagValues[idx];
                    long lagBytes = (long)(lag * 2000);
                    String primaryLsn = "0/" + (baseLsn + idx * 200);
                    String standbyLsn = "0/" + (baseLsn + idx * 200 - (int)(lag * 100));
                    
                    jdbcTemplate.update("INSERT INTO dr_metrics (config_id, collection_time, primary_lsn, standby_lsn, replication_lag_bytes, replication_lag_sec, is_primary_alive, is_standby_alive, last_heartbeat) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                            cluster, time, primaryLsn, standbyLsn, lagBytes, lag, true, true, time);
                }
            }
            
            System.out.println("✅ 监控指标数据初始化成功");
        } catch (Exception e) {
            System.err.println("⚠️ 监控指标数据初始化失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void initBackupSets() {
        try {
            jdbcTemplate.execute("DELETE FROM dr_backup_set");
            
            LocalDateTime now = LocalDateTime.now();
            
            Object[][] backups = {
                    {1, "full", now.minusDays(7), 1024L * 1024 * 1024, "/backups/full_20260515", true, "异地存储中心A", 30, true},
                    {2, "full", now.minusDays(7), 800L * 1024 * 1024, "/backups/full_20260515_b", true, "异地存储中心B", 30, true},
                    {3, "full", now.minusDays(7), 1200L * 1024 * 1024, "/backups/full_20260515_c", true, "异地存储中心C", 30, true},
                    {1, "incremental", now.minusDays(6), 500L * 1024 * 1024, "/backups/incr_20260516", false, null, 7, true},
                    {1, "incremental", now.minusDays(5), 400L * 1024 * 1024, "/backups/incr_20260517", false, null, 7, true},
                    {1, "incremental", now.minusDays(4), 600L * 1024 * 1024, "/backups/incr_20260518", false, null, 7, true},
                    {1, "incremental", now.minusDays(3), 350L * 1024 * 1024, "/backups/incr_20260519", true, "异地存储中心A", 7, true},
                    {1, "incremental", now.minusDays(2), 450L * 1024 * 1024, "/backups/incr_20260520", false, null, 7, true},
                    {1, "incremental", now.minusDays(1), 550L * 1024 * 1024, "/backups/incr_20260521", false, null, 7, true},
                    {2, "incremental", now.minusDays(1), 480L * 1024 * 1024, "/backups/incr_20260521_b", true, "异地存储中心B", 7, true},
                    {4, "full", now.minusDays(14), 1500L * 1024 * 1024, "/backups/offsite_full_20260508", true, "异地灾备中心", 60, true},
                    {4, "incremental", now.minusDays(1), 300L * 1024 * 1024, "/backups/offsite_incr_20260521", true, "异地灾备中心", 7, true}
            };
            
            for (Object[] backup : backups) {
                jdbcTemplate.update("INSERT INTO dr_backup_set (config_id, backup_type, backup_time, backup_size_bytes, backup_path, is_offsite, offsite_location, retention_days, integrity_check_passed) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        backup[0], backup[1], backup[2], backup[3], backup[4], backup[5], backup[6], backup[7], backup[8]);
            }
            System.out.println("✅ 备份集数据初始化成功");
        } catch (Exception e) {
            System.err.println("⚠️ 备份集数据初始化失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
