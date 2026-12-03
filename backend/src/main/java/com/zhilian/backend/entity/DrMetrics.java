package com.zhilian.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
     * @Author: zgj
     * @Date: 2026/12/2 13:30
     * @Description: 监控指标实体类，存储DR集群的实时监控数据
     **/
@Data
@TableName("dr_metrics")
public class DrMetrics {

    @TableId(type = IdType.AUTO)
    /** 指标ID */
    private Integer metricId;

    /** 集群配置ID */
    private Integer configId;

    /** 数据采集时间 */
    private LocalDateTime collectionTime;

    /** 主节点LSN */
    private String primaryLsn;

    /** 备节点LSN */
    private String standbyLsn;

    /** 复制延迟（字节） */
    private Long replicationLagBytes;

    /** 复制延迟（秒） */
    private java.math.BigDecimal replicationLagSec;

    /** 主节点是否存活 */
    private Boolean isPrimaryAlive;

    /** 备节点是否存活 */
    private Boolean isStandbyAlive;

    /** 最后心跳时间 */
    private LocalDateTime lastHeartbeat;
}
