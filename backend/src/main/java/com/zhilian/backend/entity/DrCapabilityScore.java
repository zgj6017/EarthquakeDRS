package com.zhilian.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;

/**
     * @Author: zgj
     * @Date: 2026/12/7 14:00
     * @Description: 能力评分实体类，存储演练的能力评分结果
     **/
@Data
@TableName("dr_capability_score")
public class DrCapabilityScore {

    @TableId(type = IdType.AUTO)
    /** 评分ID */
    private Integer scoreId;

    /** 演练记录ID */
    private Integer drillId;

    /** 评分日期 */
    private LocalDate scoringDate;

    /** RTO达标率（%） */
    private java.math.BigDecimal rtoComplianceRate;

    /** RPO达标率（%） */
    private java.math.BigDecimal rpoComplianceRate;

    /** 月度演练频率 */
    private Integer drillFrequencyMonth;

    /** 平均切换时间（秒） */
    private java.math.BigDecimal avgSwitchoverTimeSec;

    /** 备份覆盖率（%） */
    private java.math.BigDecimal backupCoverageRate;

    /** 异地备份比例（%） */
    private java.math.BigDecimal offsiteBackupRatio;

    /** 总分（0-100） */
    private Integer totalScore;

    /** 等级（A/B/C/D） */
    private String grade;
}
