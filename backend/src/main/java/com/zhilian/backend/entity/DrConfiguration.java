package com.zhilian.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
     * @Author: zgj
     * @Date: 2026/12/1 10:00
     * @Description: DR集群配置实体类，存储集群的主备配置信息
     **/
@Data
@TableName("dr_configuration")
public class DrConfiguration {

    @TableId(type = IdType.AUTO)
    /** 配置ID */
    private Integer configId;

    /** 集群名称 */
    private String clusterName;

    /** 主节点主机地址 */
    private String primaryHost;

    /** 主节点端口 */
    private Integer primaryPort;

    /** 备节点主机地址 */
    private String standbyHost;

    /** 备节点端口 */
    private Integer standbyPort;

    /** 复制模式（同步/异步） */
    private String replicationMode;

    /** 是否启用自动故障切换 */
    private Boolean autoFailoverEnabled;

    /** 心跳间隔（秒） */
    private Integer heartbeatIntervalSec;

    /** 故障切换阈值（秒） */
    private Integer failoverThresholdSec;

    /** 最后健康检查时间 */
    private LocalDateTime lastHealthCheck;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}
