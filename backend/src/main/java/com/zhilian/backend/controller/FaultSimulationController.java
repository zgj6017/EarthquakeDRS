package com.zhilian.backend.controller;

import com.zhilian.backend.common.Result;
import com.zhilian.backend.dto.SimulateFaultRequest;
import com.zhilian.backend.service.FaultSimulationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
     * @Author: zgj
     * @Date: 2026/12/4 10:00
     * @Description: 故障模拟控制器，提供故障模拟相关接口
     **/
@RestController
@RequestMapping("/api/dr/simulate")
@CrossOrigin(origins = "*")
public class FaultSimulationController {

    @Autowired
    private FaultSimulationService faultSimulationService;

    /**
     * @Author: zgj
     * @Date: 2026/12/4 10:15
     * @Param: request - 故障模拟请求
     * @Return: Result<Map<String, Object>> - 模拟结果
     * @Description: 模拟故障发生
     **/
    @PostMapping("/fault")
    public Result<Map<String, Object>> simulateFault(@RequestBody SimulateFaultRequest request) {
        Map<String, Object> result = faultSimulationService.simulateFault(request);
        if (result == null) {
            return Result.error("模拟故障失败");
        }
        return Result.success(result);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/4 10:30
     * @Param: id - 模拟记录ID
     * @Return: Result<Map<String, Object>> - 停止结果
     * @Description: 停止故障模拟
     **/
    @PostMapping("/fault/{id}/stop")
    public Result<Map<String, Object>> stopFaultSimulation(@PathVariable int id) {
        Map<String, Object> result = faultSimulationService.stopSimulation(id);
        if (result == null) {
            return Result.error("未找到该模拟记录");
        }
        return Result.success(result);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/4 10:45
     * @Param: 无
     * @Return: Result<List<Map<String, Object>>> - 模拟记录列表
     * @Description: 获取所有故障模拟记录
     **/
    @GetMapping("/faults")
    public Result<List<Map<String, Object>>> getFaultSimulations() {
        return Result.success(faultSimulationService.getAllSimulations());
    }
}
