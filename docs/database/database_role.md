# 数据库及用户创建脚本

## 适用环境
- 数据库：MySQL 8.0+
- 字符集：UTF-8 (utf8mb4)

## 执行说明

1. 使用具有超级管理员权限的用户（如 root）登录 MySQL
2. 按顺序执行以下脚本
3. 确保数据库服务正常运行

---

## 完整脚本

```sql
-- =============================================
-- 地震灾备演练与应急管理系统
-- 数据库及用户创建脚本
-- 适用数据库：MySQL 8.0+
-- =============================================

-- 1. 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS `dr_system` 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- 2. 创建用户（如果不存在）
-- 注意：MySQL 8.0 中，创建用户和授权需要分开执行
CREATE USER IF NOT EXISTS 'dr_manager'@'%' IDENTIFIED BY 'dr_system123456';
CREATE USER IF NOT EXISTS 'dr_manager'@'localhost' IDENTIFIED BY 'dr_system123456';

-- 3. 授予数据库所有权限
GRANT ALL PRIVILEGES ON `dr_system`.* TO 'dr_manager'@'%';
GRANT ALL PRIVILEGES ON `dr_system`.* TO 'dr_manager'@'localhost';

-- 4. 授予全局的SHOW DATABASES权限（方便查看数据库列表，可选）
GRANT SHOW DATABASES ON *.* TO 'dr_manager'@'%';
GRANT SHOW DATABASES ON *.* TO 'dr_manager'@'localhost';

-- 5. 刷新权限
FLUSH PRIVILEGES;
```

---

## 用户说明

| 用户名 | 密码 | 权限范围 | 用途 |
|--------|------|----------|------|
| dr_manager | dr_system123456 | dr_system 数据库全部权限 | 应用程序连接数据库使用 |

## 连接信息

```
数据库名：dr_system
用户名：dr_manager
密码：dr_system123456
端口：3306（MySQL默认端口）
```

## 安全建议

1. **生产环境**：请使用更复杂的密码，建议包含大小写字母、数字和特殊字符
2. **网络访问**：根据实际情况限制允许访问的IP地址范围（将 `'%'` 替换为具体IP）
3. **权限最小化**：如果应用程序不需要某些权限（如 DROP），可以适当限制

## 后续步骤

创建完数据库和用户后，执行以下脚本完成初始化：

1. `docs/database/tables.md` - 创建所有业务表
2. `docs/database/init_user.sql` - 初始化用户数据
