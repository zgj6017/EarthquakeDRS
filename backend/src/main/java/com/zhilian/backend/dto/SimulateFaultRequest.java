package com.zhilian.backend.dto;

import lombok.Data;

/**
     * @Author: zgj
     * @Date: 2026/12/4 09:00
     * @Description: 故障模拟请求DTO
     **/
@Data
public class SimulateFaultRequest {
    /** 集群配置ID */
    private Integer configId;
    /** 故障类型 */
    private String faultType;
    /** 持续时间（秒） */
    private Integer durationSec;
    /** 集群名称 */
    private String clusterName;
}
