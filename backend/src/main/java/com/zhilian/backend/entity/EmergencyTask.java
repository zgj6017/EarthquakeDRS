package com.zhilian.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
     * @Author: zgj
     * @Date: 2026/12/3 14:30
     * @Description: 应急任务实体类，存储演练中的任务信息
     **/
@Data
@TableName("dr_emergency_task")
public class EmergencyTask {

    @TableId(type = IdType.AUTO)
    /** 任务ID */
    private Integer taskId;

    /** 演练记录ID */
    private Integer drillId;

    /** 任务类型（data_check/failover/disaster_report/user_notify） */
    private String taskType;

    /** 任务分配人 */
    private String assignedTo;

    /** 分配时间 */
    private LocalDateTime assignedAt;

    /** 完成时间 */
    private LocalDateTime completedAt;

    /** 响应时间（秒） */
    private Integer responseTimeSec;

    /** 任务状态（pending/completed） */
    private String taskStatus;

    /** 任务结果 */
    private String taskResult;
}
