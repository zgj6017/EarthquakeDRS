package com.zhilian.backend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhilian.backend.dto.CompleteTaskRequest;
import com.zhilian.backend.entity.EmergencyTask;
import com.zhilian.backend.mapper.EmergencyTaskMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
     * @Author: zgj
     * @Date: 2026/12/3 15:00
     * @Description: 应急任务服务类，负责应急任务的查询和完成操作
     **/
@Service
public class EmergencyTaskService extends ServiceImpl<EmergencyTaskMapper, EmergencyTask> {

    /**
     * @Author: zgj
     * @Date: 2026/12/3 15:15
     * @Param: drillId - 演练记录ID
     * @Return: List<Map<String, Object>> - 任务详情列表
     * @Description: 根据演练ID获取任务列表，包含任务类型中文名称
     **/
    public List<Map<String, Object>> getTasksByDrillIdWithDetails(Integer drillId) {
        List<EmergencyTask> tasks = getTasksByDrillId(drillId);
        List<Map<String, Object>> result = new ArrayList<>();

        for (EmergencyTask task : tasks) {
            Map<String, Object> taskMap = new HashMap<>();
            taskMap.put("taskId", task.getTaskId());
            taskMap.put("drillId", task.getDrillId());
            taskMap.put("taskType", task.getTaskType());
            taskMap.put("taskTypeName", getTaskTypeName(task.getTaskType()));
            taskMap.put("assignedTo", task.getAssignedTo());
            taskMap.put("assignedAt", task.getAssignedAt());
            taskMap.put("completedAt", task.getCompletedAt());
            taskMap.put("responseTimeSec", task.getResponseTimeSec());
            taskMap.put("taskStatus", task.getTaskStatus());
            taskMap.put("taskResult", task.getTaskResult());
            result.add(taskMap);
        }

        return result;
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 15:30
     * @Param: drillId - 演练记录ID
     * @Return: List<EmergencyTask> - 任务列表
     * @Description: 根据演练ID获取原始任务列表
     **/
    public List<EmergencyTask> getTasksByDrillId(Integer drillId) {
        return list(new LambdaQueryWrapper<EmergencyTask>()
                .eq(EmergencyTask::getDrillId, drillId)
                .orderByAsc(EmergencyTask::getTaskId));
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 15:45
     * @Param: id - 任务ID, request - 完成任务请求
     * @Return: Map<String, Object> - 任务完成结果
     * @Description: 完成应急任务，更新任务状态和响应时间
     **/
    @Transactional
    public Map<String, Object> completeTask(Integer id, CompleteTaskRequest request) {
        EmergencyTask task = getById(id);
        if (task == null) {
            return null;
        }

        task.setTaskStatus("completed");
        task.setTaskResult(request.getTaskResult());
        task.setResponseTimeSec(request.getResponseTimeSec());
        task.setCompletedAt(LocalDateTime.now());
        updateById(task);

        Map<String, Object> result = new HashMap<>();
        result.put("taskId", task.getTaskId());
        result.put("taskStatus", task.getTaskStatus());
        result.put("completedAt", task.getCompletedAt());
        result.put("responseTimeSec", task.getResponseTimeSec());

        return result;
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 16:00
     * @Param: taskType - 任务类型代码
     * @Return: String - 任务类型中文名称
     * @Description: 将任务类型代码转换为中文名称
     **/
    private String getTaskTypeName(String taskType) {
        Map<String, String> typeNames = new HashMap<>();
        typeNames.put("data_check", "数据检查");
        typeNames.put("failover", "主备切换");
        typeNames.put("disaster_report", "灾情上报");
        typeNames.put("user_notify", "用户通知");
        return typeNames.getOrDefault(taskType, taskType);
    }
}
