package com.zhilian.backend.controller;

import com.zhilian.backend.common.Result;
import com.zhilian.backend.entity.DisasterScenario;
import com.zhilian.backend.service.DisasterScenarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
     * @Author: zgj
     * @Date: 2026/12/3 10:00
     * @Description: 灾难场景控制器，提供灾难场景的CRUD接口
     **/
@RestController
@RequestMapping("/api/dr/scenarios")
@CrossOrigin(origins = "*")
public class DisasterScenarioController {

    @Autowired
    private DisasterScenarioService disasterScenarioService;

    /**
     * @Author: zgj
     * @Date: 2026/12/3 10:15
     * @Param: 无
     * @Return: Result<List<DisasterScenario>> - 所有灾难场景
     * @Description: 获取所有灾难场景
     **/
    @GetMapping
    public Result<List<DisasterScenario>> getAllScenarios() {
        return Result.success(disasterScenarioService.getAllScenarios());
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 10:30
     * @Param: id - 场景ID
     * @Return: Result<DisasterScenario> - 灾难场景
     * @Description: 根据ID获取灾难场景
     **/
    @GetMapping("/{id}")
    public Result<DisasterScenario> getScenarioById(@PathVariable Integer id) {
        DisasterScenario scenario = disasterScenarioService.getScenarioById(id);
        if (scenario == null) {
            return Result.error("场景不存在");
        }
        return Result.success(scenario);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 10:45
     * @Param: scenario - 灾难场景实体
     * @Return: Result<Void> - 创建结果
     * @Description: 创建灾难场景
     **/
    @PostMapping
    public Result<Void> createScenario(@RequestBody DisasterScenario scenario) {
        boolean success = disasterScenarioService.createScenario(scenario);
        if (!success) {
            return Result.error("创建场景失败");
        }
        return Result.success();
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 11:00
     * @Param: id - 场景ID, scenario - 灾难场景实体
     * @Return: Result<Void> - 更新结果
     * @Description: 更新灾难场景
     **/
    @PutMapping("/{id}")
    public Result<Void> updateScenario(@PathVariable Integer id, @RequestBody DisasterScenario scenario) {
        scenario.setScenarioId(id);
        boolean success = disasterScenarioService.updateScenario(scenario);
        if (!success) {
            return Result.error("更新场景失败");
        }
        return Result.success();
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 11:15
     * @Param: id - 场景ID
     * @Return: Result<Void> - 删除结果
     * @Description: 删除灾难场景
     **/
    @DeleteMapping("/{id}")
    public Result<Void> deleteScenario(@PathVariable Integer id) {
        boolean success = disasterScenarioService.deleteScenario(id);
        if (!success) {
            return Result.error("删除场景失败，该场景可能已被演练引用");
        }
        return Result.success();
    }
}
