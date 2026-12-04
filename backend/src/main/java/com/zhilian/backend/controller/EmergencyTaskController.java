package com.zhilian.backend.controller;

import com.zhilian.backend.common.Result;
import com.zhilian.backend.dto.CompleteTaskRequest;
import com.zhilian.backend.service.EmergencyTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
     * @Author: zgj
     * @Date: 2026/12/3 15:30
     * @Description: 应急任务控制器，提供任务查询和完成接口
     **/
@RestController
@RequestMapping("/api/dr/tasks")
@CrossOrigin(origins = "*")
public class EmergencyTaskController {

    @Autowired
    private EmergencyTaskService emergencyTaskService;

    /**
     * @Author: zgj
     * @Date: 2026/12/3 15:45
     * @Param: drillId - 演练记录ID
     * @Return: Result<List<Map<String, Object>>> - 任务列表
     * @Description: 根据演练ID获取任务列表
     **/
    @GetMapping
    public Result<List<Map<String, Object>>> getTasksByDrillId(@RequestParam Integer drillId) {
        return Result.success(emergencyTaskService.getTasksByDrillIdWithDetails(drillId));
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 16:00
     * @Param: id - 任务ID, request - 完成任务请求
     * @Return: Result<Map<String, Object>> - 任务完成结果
     * @Description: 完成应急任务
     **/
    @PutMapping("/{id}/complete")
    public Result<Map<String, Object>> completeTask(@PathVariable Integer id, @RequestBody CompleteTaskRequest request) {
        Map<String, Object> result = emergencyTaskService.completeTask(id, request);
        if (result == null) {
            return Result.error("完成任务失败");
        }
        return Result.success(result);
    }
}
