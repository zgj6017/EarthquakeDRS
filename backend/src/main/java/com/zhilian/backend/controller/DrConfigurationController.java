package com.zhilian.backend.controller;

import com.zhilian.backend.common.Result;
import com.zhilian.backend.entity.DrConfiguration;
import com.zhilian.backend.service.DrConfigurationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
     * @Author: zgj
     * @Date: 2026/12/3 11:30
     * @Description: 集群配置控制器，提供DR集群配置的CRUD接口
     **/
@RestController
@RequestMapping("/api/dr/configs")
@CrossOrigin(origins = "*")
public class DrConfigurationController {

    @Autowired
    private DrConfigurationService drConfigurationService;

    /**
     * @Author: zgj
     * @Date: 2026/12/3 11:45
     * @Param: 无
     * @Return: Result<List<DrConfiguration>> - 所有集群配置
     * @Description: 获取所有DR集群配置
     **/
    @GetMapping
    public Result<List<DrConfiguration>> getAllConfigs() {
        return Result.success(drConfigurationService.getAllConfigs());
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 12:00
     * @Param: id - 配置ID
     * @Return: Result<DrConfiguration> - 集群配置
     * @Description: 根据ID获取集群配置
     **/
    @GetMapping("/{id}")
    public Result<DrConfiguration> getConfigById(@PathVariable Integer id) {
        DrConfiguration config = drConfigurationService.getConfigById(id);
        if (config == null) {
            return Result.error("配置不存在");
        }
        return Result.success(config);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 12:15
     * @Param: config - 集群配置实体
     * @Return: Result<Void> - 创建结果
     * @Description: 创建集群配置
     **/
    @PostMapping
    public Result<Void> createConfig(@RequestBody DrConfiguration config) {
        boolean success = drConfigurationService.createConfig(config);
        if (!success) {
            return Result.error("创建配置失败");
        }
        return Result.success();
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 12:30
     * @Param: id - 配置ID, config - 集群配置实体
     * @Return: Result<Void> - 更新结果
     * @Description: 更新集群配置
     **/
    @PutMapping("/{id}")
    public Result<Void> updateConfig(@PathVariable Integer id, @RequestBody DrConfiguration config) {
        config.setConfigId(id);
        boolean success = drConfigurationService.updateConfig(config);
        if (!success) {
            return Result.error("更新配置失败");
        }
        return Result.success();
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 12:45
     * @Param: id - 配置ID
     * @Return: Result<Void> - 删除结果
     * @Description: 删除集群配置
     **/
    @DeleteMapping("/{id}")
    public Result<Void> deleteConfig(@PathVariable Integer id) {
        boolean success = drConfigurationService.deleteConfig(id);
        if (!success) {
            return Result.error("删除配置失败，该配置可能已被演练引用");
        }
        return Result.success();
    }
}
