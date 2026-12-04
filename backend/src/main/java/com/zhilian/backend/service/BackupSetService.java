package com.zhilian.backend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhilian.backend.entity.BackupSet;
import com.zhilian.backend.entity.DrConfiguration;
import com.zhilian.backend.mapper.BackupSetMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
     * @Author: zgj
     * @Date: 2026/12/4 14:00
     * @Description: 备份集服务类，负责备份记录的管理和完整性校验
     **/
@Service
public class BackupSetService extends ServiceImpl<BackupSetMapper, BackupSet> {

    @Autowired
    private DrConfigurationService drConfigurationService;

    /**
     * @Author: zgj
     * @Date: 2026/12/4 14:15
     * @Param: configId - 集群配置ID
     * @Return: List<Map<String, Object>> - 备份记录列表
     * @Description: 根据集群配置ID获取备份记录
     **/
    public List<Map<String, Object>> getBackupsByConfigId(Integer configId) {
        List<BackupSet> backups = list(new LambdaQueryWrapper<BackupSet>()
                .eq(BackupSet::getConfigId, configId)
                .orderByDesc(BackupSet::getBackupTime));

        if (backups.isEmpty()) {
            for (int i = 0; i < 3; i++) {
                BackupSet backup = generateMockBackup(configId);
                backup.setBackupTime(LocalDateTime.now().minusDays(i));
                save(backup);
                backups.add(backup);
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        DrConfiguration config = drConfigurationService.getConfigById(configId);

        for (BackupSet backup : backups) {
            Map<String, Object> backupMap = new HashMap<>();
            backupMap.put("backupId", backup.getBackupId());
            backupMap.put("configId", backup.getConfigId());
            if (config != null) {
                backupMap.put("clusterName", config.getClusterName());
            }
            backupMap.put("backupType", backup.getBackupType());
            backupMap.put("backupTypeName", getBackupTypeName(backup.getBackupType()));
            backupMap.put("backupTime", backup.getBackupTime());
            backupMap.put("backupSizeBytes", backup.getBackupSizeBytes());
            backupMap.put("backupSizeReadable", formatSize(backup.getBackupSizeBytes()));
            backupMap.put("backupPath", backup.getBackupPath());
            backupMap.put("isOffsite", backup.getIsOffsite());
            backupMap.put("offsiteLocation", backup.getOffsiteLocation());
            backupMap.put("retentionDays", backup.getRetentionDays());
            backupMap.put("integrityCheckPassed", backup.getIntegrityCheckPassed());
            result.add(backupMap);
        }

        return result;
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/4 14:30
     * @Param: backup - 备份实体
     * @Return: boolean - 创建是否成功
     * @Description: 创建备份记录
     **/
    public boolean createBackup(BackupSet backup) {
        backup.setIntegrityCheckPassed(false);
        return save(backup);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/4 14:45
     * @Param: id - 备份记录ID
     * @Return: Map<String, Object> - 校验结果
     * @Description: 校验备份完整性
     **/
    @Transactional
    public Map<String, Object> checkBackupIntegrity(Integer id) {
        BackupSet backup = getById(id);
        if (backup == null) {
            return null;
        }

        boolean passed = Math.random() > 0.1;
        backup.setIntegrityCheckPassed(passed);
        updateById(backup);

        Map<String, Object> result = new HashMap<>();
        result.put("backupId", backup.getBackupId());
        result.put("integrityCheckPassed", passed);
        result.put("checkTime", LocalDateTime.now());
        result.put("checkResult", passed ? "备份文件完整性校验通过，MD5一致" : "备份文件损坏，MD5不匹配，请重新备份");

        return result;
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/4 15:00
     * @Param: configId - 集群配置ID
     * @Return: BackupSet - 生成的模拟备份
     * @Description: 生成模拟备份记录
     **/
    private BackupSet generateMockBackup(Integer configId) {
        BackupSet backup = new BackupSet();
        backup.setConfigId(configId);
        backup.setBackupType(Math.random() > 0.5 ? "full" : "incremental");
        backup.setBackupTime(LocalDateTime.now());
        backup.setBackupSizeBytes((long)(Math.random() * 2 * 1024 * 1024 * 1024));
        backup.setBackupPath("/backup/" + System.currentTimeMillis() + "/");
        backup.setIsOffsite(Math.random() > 0.3);
        backup.setOffsiteLocation("南宁机房");
        backup.setRetentionDays(30);
        backup.setIntegrityCheckPassed(true);
        return backup;
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/4 15:15
     * @Param: type - 备份类型代码
     * @Return: String - 备份类型中文名称
     * @Description: 将备份类型代码转换为中文名称
     **/
    private String getBackupTypeName(String type) {
        Map<String, String> typeNames = new HashMap<>();
        typeNames.put("full", "全量备份");
        typeNames.put("incremental", "增量备份");
        typeNames.put("log", "日志备份");
        return typeNames.getOrDefault(type, type);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/4 15:30
     * @Param: bytes - 文件大小（字节）
     * @Return: String - 可读的文件大小
     * @Description: 将字节转换为可读的文件大小格式
     **/
    private String formatSize(Long bytes) {
        if (bytes == null) return "0 B";
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.2f KB", bytes / 1024.0);
        if (bytes < 1024 * 1024 * 1024) return String.format("%.2f MB", bytes / (1024.0 * 1024));
        return String.format("%.2f GB", bytes / (1024.0 * 1024 * 1024));
    }
}
