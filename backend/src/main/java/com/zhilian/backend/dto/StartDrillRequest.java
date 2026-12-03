package com.zhilian.backend.dto;

import lombok.Data;

/**
 * @Author: zgj
 * @Date: 2026/12/2 11:00
 * @Description: 开始演练请求DTO，用于管理员创建演练任务
 **/
@Data
public class StartDrillRequest {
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
     * RTO目标值（秒）
     */
    private Integer rtoTargetSec;

    /**
     * RPO目标值（秒）
     */
    private Integer rpoTargetSec;

    /**
     * 是否自动切换
     */
    private Boolean isAutoFailover;

    /**
     * 被分配人（应急响应人员用户名）
     */
    private String assignee;
}
