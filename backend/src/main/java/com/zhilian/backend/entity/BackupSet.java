package com.zhilian.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
     * @Author: zgj
     * @Date: 2026/12/4 13:30
     * @Description: 备份集实体类，存储备份记录信息
     **/
@Data
@TableName("dr_backup_set")
public class BackupSet {

    @TableId(type = IdType.AUTO)
    /** 备份ID */
    private Integer backupId;

    /** 集群配置ID */
    private Integer configId;

    /** 备份类型（full/incremental/log） */
    private String backupType;

    /** 备份时间 */
    private LocalDateTime backupTime;

    /** 备份大小（字节） */
    private Long backupSizeBytes;

    /** 备份路径 */
    private String backupPath;

    /** 是否异地备份 */
    private Boolean isOffsite;

    /** 异地备份位置 */
    private String offsiteLocation;

    /** 保留天数 */
    private Integer retentionDays;

    /** 完整性校验是否通过 */
    private Boolean integrityCheckPassed;
}
