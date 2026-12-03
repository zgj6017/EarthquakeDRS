package com.zhilian.backend.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
     * @Author: zgj
     * @Date: 2026/12/1 09:00
     * @Description: 用户实体类，存储用户基本信息
     **/
@Data
@TableName("dr_user")
public class User {
    /**
     * 用户ID（主键）
     */
    @TableId(type = IdType.AUTO)
    private Long userId;

    /**
     * 用户名（登录账号）
     */
    private String username;

    /**
     * 密码（MD5加密）
     */
    private String password;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 邮箱地址
     */
    private String email;

    /**
     * 手机号码
     */
    private String phone;

    /**
     * 角色（admin/responder）
     */
    private String role;

    /**
     * 状态（1-启用，0-禁用）
     */
    private Integer status;

    /**
     * 创建时间（自动填充）
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 更新时间（自动填充）
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
