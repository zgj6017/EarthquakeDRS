package com.zhilian.backend.controller;

import com.zhilian.backend.common.Result;
import com.zhilian.backend.service.DrMetricsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
     * @Author: zgj
     * @Date: 2026/12/2 15:30
     * @Description: 监控指标控制器，提供DR集群监控数据查询接口
     **/
@RestController
@RequestMapping("/api/dr/metrics")
@CrossOrigin(origins = "*")
public class DrMetricsController {

    @Autowired
    private DrMetricsService drMetricsService;

    /**
     * @Author: zgj
     * @Date: 2026/12/2 15:45
     * @Param: configId - 集群配置ID
     * @Return: Result<Map<String, Object>> - 最新监控指标
     * @Description: 获取指定集群的最新监控指标
     **/
    @GetMapping("/latest")
    public Result<Map<String, Object>> getLatestMetric(@RequestParam Integer configId) {
        Map<String, Object> metric = drMetricsService.getLatestMetric(configId);
        if (metric == null) {
            return Result.error("获取监控指标失败");
        }
        return Result.success(metric);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/2 16:00
     * @Param: configId - 集群配置ID, startTime - 开始时间, endTime - 结束时间
     * @Return: Result<Map<String, Object>> - 历史监控指标
     * @Description: 获取指定时间段内的历史监控指标
     **/
    @GetMapping("/history")
    public Result<Map<String, Object>> getHistoryMetrics(
            @RequestParam Integer configId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        Map<String, Object> metrics = drMetricsService.getHistoryMetrics(configId, startTime, endTime);
        if (metrics == null) {
            return Result.error("获取历史监控指标失败");
        }
        return Result.success(metrics);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/2 16:15
     * @Param: 无
     * @Return: Result<List<Map<String, Object>>> - 所有集群状态
     * @Description: 获取所有集群的最新健康状态
     **/
    @GetMapping("/all-clusters")
    public Result<List<Map<String, Object>>> getAllClustersStatus() {
        return Result.success(drMetricsService.getAllClustersLatestStatus());
    }
}
