package com.zhilian.backend.controller;

import com.zhilian.backend.common.Result;
import com.zhilian.backend.service.DrCapabilityScoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @Author: zgj
 * @Date: 2026/12/5 14:20
 * @Description: 能力评分控制器，提供评分查询和趋势分析接口
 **/
@RestController
@RequestMapping("/api/dr/scores")
@CrossOrigin(origins = "*")
public class DrCapabilityScoreController {

    @Autowired
    private DrCapabilityScoreService drCapabilityScoreService;

    /**
     * @Author: zgj
     * @Date: 2026/12/5 14:30
     * @Param: drillId - 演练记录ID
     * @Return: Result<Map<String, Object>> - 评分详情结果
     * @Description: 根据演练ID获取能力评分详情
     **/
    @GetMapping
    public Result<Map<String, Object>> getScoreByDrillId(@RequestParam Integer drillId) {
        Map<String, Object> score = drCapabilityScoreService.getScoreByDrillId(drillId);
        if (score == null) {
            return Result.error("获取评分失败");
        }
        return Result.success(score);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/5 14:45
     * @Param: configId - 集群配置ID（可选）, userName - 用户名（可选）
     * @Return: Result<Map<String, Object>> - 评分趋势结果
     * @Description: 获取评分趋势数据，管理员按集群查询，响应人员按用户名查询
     **/
    @GetMapping("/trend")
    public Result<Map<String, Object>> getScoreTrend(
            @RequestParam(required = false) Integer configId,
            @RequestParam(required = false) String userName) {
        Map<String, Object> trend = drCapabilityScoreService.getScoreTrend(configId, userName);
        if (trend == null) {
            return Result.error("获取评分趋势失败");
        }
        return Result.success(trend);
    }
}
