package com.zhilian.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
     * @Author: zgj
     * @Date: 2026/12/1 11:00
     * @Description: 灾难场景实体类，存储地震灾难场景参数
     **/
@Data
@TableName("dr_disaster_scenario")
public class DisasterScenario {

    @TableId(type = IdType.AUTO)
    /** 场景ID */
    private Integer scenarioId;

    /** 场景名称 */
    private String scenarioName;

    /** 地震震级 */
    private java.math.BigDecimal earthquakeMagnitude;

    /** 震中距离（公里） */
    private Integer epicenterDistanceKm;

    /** 余震次数 */
    private Integer aftershockCount;

    /** 是否有降雨 */
    private Boolean hasRainfall;

    /** 降雨量（毫米） */
    private Integer rainfallMm;

    /** 是否模拟停电 */
    private Boolean powerOutageSimulated;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 创建人 */
    private String createdBy;
}
