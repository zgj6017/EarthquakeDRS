package com.zhilian.backend.controller;

import com.zhilian.backend.common.Result;
import com.zhilian.backend.entity.BackupSet;
import com.zhilian.backend.service.BackupSetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
     * @Author: zgj
     * @Date: 2026/12/4 11:00
     * @Description: 备份集控制器，提供备份记录查询和完整性校验接口
     **/
@RestController
@RequestMapping("/api/dr/backups")
@CrossOrigin(origins = "*")
public class BackupSetController {

    @Autowired
    private BackupSetService backupSetService;

    /**
     * @Author: zgj
     * @Date: 2026/12/4 11:15
     * @Param: configId - 集群配置ID
     * @Return: Result<List<Map<String, Object>>> - 备份记录列表
     * @Description: 根据集群配置ID获取备份记录
     **/
    @GetMapping
    public Result<List<Map<String, Object>>> getBackupsByConfigId(@RequestParam Integer configId) {
        return Result.success(backupSetService.getBackupsByConfigId(configId));
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/4 11:30
     * @Param: backup - 备份实体
     * @Return: Result<Void> - 创建结果
     * @Description: 创建备份记录
     **/
    @PostMapping
    public Result<Void> createBackup(@RequestBody BackupSet backup) {
        boolean success = backupSetService.createBackup(backup);
        if (!success) {
            return Result.error("创建备份记录失败");
        }
        return Result.success();
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/4 11:45
     * @Param: id - 备份记录ID
     * @Return: Result<Map<String, Object>> - 校验结果
     * @Description: 校验备份完整性
     **/
    @PostMapping("/{id}/check")
    public Result<Map<String, Object>> checkBackupIntegrity(@PathVariable Integer id) {
        Map<String, Object> result = backupSetService.checkBackupIntegrity(id);
        if (result == null) {
            return Result.error("校验备份完整性失败");
        }
        return Result.success(result);
    }
}
