package com.zhilian.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author: zgj
 * @Date: 2026/12/2 10:00
 * @Description: 演练记录实体类，存储演练的基本信息和执行结果
 **/
@Data
@TableName("dr_drill_record")
public class DrDrillRecord {

    /**
     * 演练记录ID（主键）
     */
    @TableId(type = IdType.AUTO)
    private Integer drillId;

    /**
     * 灾难场景ID
     */
    private Integer scenarioId;

    /**
     * 集群配置ID
     */
    private Integer configId;

    /**
     * 演练名称
     */
    private String drillName;

    /**
     * 演练开始时间
     */
    private LocalDateTime drillStartTime;

    /**
     * 演练结束时间
     */
    private LocalDateTime drillEndTime;

    /**
     * RTO目标值（秒）
     */
    private Integer rtoTargetSec;

    /**
     * RTO实际值（秒）
     */
    private Integer rtoActualSec;

    /**
     * RPO目标值（秒）
     */
    private Integer rpoTargetSec;

    /**
     * RPO实际值（秒）
     */
    private Integer rpoActualSec;

    /**
     * 是否自动切换
     */
    private Boolean isAutoFailover;

    /**
     * 切换时长（秒）
     */
    private Integer switchoverDurationSec;

    /**
     * 数据丢失量（字节）
     */
    private Long dataLossBytes;

    /**
     * 演练得分
     */
    private Integer drillScore;

    /**
     * 演练状态（pending/running/success/failed）
     */
    private String drillStatus;

    /**
     * 负责人/被分配人
     */
    private String assignee;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}
