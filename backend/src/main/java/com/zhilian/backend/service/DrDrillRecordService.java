package com.zhilian.backend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhilian.backend.dto.StartDrillRequest;
import com.zhilian.backend.entity.*;
import com.zhilian.backend.mapper.DrDrillRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Author: zgj
 * @Date: 2026/12/4 09:30
 * @Description: 演练记录服务类，负责演练的创建、执行、完成和评分计算
 **/
@Service
public class DrDrillRecordService extends ServiceImpl<DrDrillRecordMapper, DrDrillRecord> {

    @Autowired
    private EmergencyTaskService emergencyTaskService;

    @Autowired
    private DisasterScenarioService disasterScenarioService;

    @Autowired
    private DrConfigurationService drConfigurationService;

    @Autowired
    @Lazy
    private DrCapabilityScoreService drCapabilityScoreService;

    /**
     * @Author: zgj
     * @Date: 2026/12/4 10:00
     * @Param: 无
     * @Return: List<Map<String, Object>> - 演练列表，包含场景和配置信息
     * @Description: 获取所有演练记录，包含关联的场景和配置详情
     **/
    public List<Map<String, Object>> getDrillListWithDetails() {
        List<DrDrillRecord> drills = list(new LambdaQueryWrapper<DrDrillRecord>()
                .orderByDesc(DrDrillRecord::getCreatedAt));
        List<Map<String, Object>> result = new ArrayList<>();

        for (DrDrillRecord drill : drills) {
            Map<String, Object> drillMap = new HashMap<>();
            drillMap.put("drillId", drill.getDrillId());
            drillMap.put("scenarioId", drill.getScenarioId());
            drillMap.put("configId", drill.getConfigId());
            drillMap.put("drillName", drill.getDrillName());
            drillMap.put("drillStartTime", drill.getDrillStartTime());
            drillMap.put("drillEndTime", drill.getDrillEndTime());
            drillMap.put("rtoTargetSec", drill.getRtoTargetSec());
            drillMap.put("rtoActualSec", drill.getRtoActualSec());
            drillMap.put("rpoTargetSec", drill.getRpoTargetSec());
            drillMap.put("rpoActualSec", drill.getRpoActualSec());
            drillMap.put("isAutoFailover", drill.getIsAutoFailover());
            drillMap.put("switchoverDurationSec", drill.getSwitchoverDurationSec());
            drillMap.put("dataLossBytes", drill.getDataLossBytes());
            drillMap.put("drillScore", drill.getDrillScore());
            drillMap.put("drillStatus", drill.getDrillStatus());
            drillMap.put("assignee", drill.getAssignee());
            drillMap.put("createdAt", drill.getCreatedAt());

            DisasterScenario scenario = disasterScenarioService.getScenarioById(drill.getScenarioId());
            if (scenario != null) {
                drillMap.put("scenarioName", scenario.getScenarioName());
            }

            DrConfiguration config = drConfigurationService.getConfigById(drill.getConfigId());
            if (config != null) {
                drillMap.put("configName", config.getClusterName());
            }

            result.add(drillMap);
        }

        return result;
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/4 10:30
     * @Param: id - 演练记录ID
     * @Return: Map<String, Object> - 演练详情，包含任务列表
     * @Description: 根据ID获取演练详情，包含关联的应急任务列表
     **/
    public Map<String, Object> getDrillDetail(Integer id) {
        DrDrillRecord drill = getById(id);
        if (drill == null) {
            return null;
        }

        Map<String, Object> result = new HashMap<>();
        Map<String, Object> drillInfo = new HashMap<>();
        drillInfo.put("drillId", drill.getDrillId());
        drillInfo.put("scenarioId", drill.getScenarioId());
        drillInfo.put("configId", drill.getConfigId());
        drillInfo.put("drillName", drill.getDrillName());
        drillInfo.put("drillStartTime", drill.getDrillStartTime());
        drillInfo.put("drillEndTime", drill.getDrillEndTime());
        drillInfo.put("rtoTargetSec", drill.getRtoTargetSec());
        drillInfo.put("rtoActualSec", drill.getRtoActualSec());
        drillInfo.put("rpoTargetSec", drill.getRpoTargetSec());
        drillInfo.put("rpoActualSec", drill.getRpoActualSec());
        drillInfo.put("isAutoFailover", drill.getIsAutoFailover());
        drillInfo.put("switchoverDurationSec", drill.getSwitchoverDurationSec());
        drillInfo.put("dataLossBytes", drill.getDataLossBytes());
        drillInfo.put("drillScore", drill.getDrillScore());
        drillInfo.put("drillStatus", drill.getDrillStatus());
        drillInfo.put("assignee", drill.getAssignee());

        DisasterScenario scenario = disasterScenarioService.getScenarioById(drill.getScenarioId());
        if (scenario != null) {
            drillInfo.put("scenarioName", scenario.getScenarioName());
        }

        DrConfiguration config = drConfigurationService.getConfigById(drill.getConfigId());
        if (config != null) {
            drillInfo.put("configName", config.getClusterName());
        }

        result.put("drillInfo", drillInfo);

        List<EmergencyTask> tasks = emergencyTaskService.getTasksByDrillId(id);
        List<Map<String, Object>> taskList = new ArrayList<>();
        for (EmergencyTask task : tasks) {
            Map<String, Object> taskMap = new HashMap<>();
            taskMap.put("taskId", task.getTaskId());
            taskMap.put("taskType", task.getTaskType());
            taskMap.put("taskTypeName", getTaskTypeName(task.getTaskType()));
            taskMap.put("assignedTo", task.getAssignedTo());
            taskMap.put("assignedAt", task.getAssignedAt());
            taskMap.put("completedAt", task.getCompletedAt());
            taskMap.put("responseTimeSec", task.getResponseTimeSec());
            taskMap.put("taskStatus", task.getTaskStatus());
            taskMap.put("taskResult", task.getTaskResult());
            taskList.add(taskMap);
        }
        result.put("tasks", taskList);

        return result;
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/4 11:00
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

    /**
     * @Author: zgj
     * @Date: 2026/12/4 11:15
     * @Param: request - 开始演练请求参数
     * @Return: Map<String, Object> - 创建的演练信息
     * @Description: 创建演练记录并分配应急任务（管理员发布任务）
     **/
    @Transactional
    public Map<String, Object> startDrill(StartDrillRequest request) {
        DrDrillRecord drill = new DrDrillRecord();
        drill.setScenarioId(request.getScenarioId());
        drill.setConfigId(request.getConfigId());
        drill.setDrillName(request.getDrillName());
        drill.setDrillStartTime(LocalDateTime.now());
        drill.setRtoTargetSec(request.getRtoTargetSec());
        drill.setRpoTargetSec(request.getRpoTargetSec());
        drill.setIsAutoFailover(request.getIsAutoFailover());
        drill.setAssignee(request.getAssignee());
        drill.setDrillStatus("pending");
        drill.setCreatedAt(LocalDateTime.now());
        save(drill);

        List<EmergencyTask> tasks = new ArrayList<>();
        EmergencyTask task = new EmergencyTask();
        task.setDrillId(drill.getDrillId());
        task.setTaskType("failover");
        task.setAssignedTo(request.getAssignee());
        task.setAssignedAt(LocalDateTime.now());
        task.setTaskStatus("pending");
        emergencyTaskService.save(task);
        tasks.add(task);

        Map<String, Object> result = new HashMap<>();
        result.put("drillId", drill.getDrillId());
        result.put("drillName", drill.getDrillName());
        result.put("drillStartTime", drill.getDrillStartTime());
        result.put("drillStatus", drill.getDrillStatus());
        result.put("rtoTargetSec", drill.getRtoTargetSec());
        result.put("rpoTargetSec", drill.getRpoTargetSec());
        result.put("tasks", tasks);

        return result;
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/4 11:30
     * @Param: id - 演练记录ID
     * @Return: Map<String, Object> - 演练执行信息
     * @Description: 应急响应人员开始执行演练，启动计时
     **/
    @Transactional
    public Map<String, Object> startDrillExecution(Integer id) {
        DrDrillRecord drill = getById(id);
        if (drill == null || !"pending".equals(drill.getDrillStatus())) {
            return null;
        }

        LocalDateTime startTime = LocalDateTime.now();
        drill.setDrillStatus("running");
        drill.setDrillStartTime(startTime);
        updateById(drill);

        Map<String, Object> result = new HashMap<>();
        result.put("drillId", drill.getDrillId());
        result.put("drillStatus", drill.getDrillStatus());
        result.put("drillStartTime", startTime);
        
        return result;
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/4 11:45
     * @Param: id - 演练记录ID
     * @Return: Map<String, Object> - 切换执行结果
     * @Description: 执行故障切换操作，模拟主备切换过程，记录切换时长
     **/
    public Map<String, Object> executeFailover(Integer id) {
        DrDrillRecord drill = getById(id);
        if (drill == null || !"running".equals(drill.getDrillStatus())) {
            return null;
        }

        LocalDateTime startTime = LocalDateTime.now();
        
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        LocalDateTime endTime = LocalDateTime.now();
        int duration = (int) java.time.Duration.between(startTime, endTime).getSeconds();

        drill.setSwitchoverDurationSec(duration);
        drill.setDataLossBytes(0L);
        updateById(drill);

        DrConfiguration config = drConfigurationService.getConfigById(drill.getConfigId());

        Map<String, Object> result = new HashMap<>();
        result.put("drillId", drill.getDrillId());
        result.put("switchoverStartTime", startTime);
        result.put("switchoverEndTime", endTime);
        result.put("switchoverDurationSec", duration);
        result.put("dataLossBytes", 0L);
        if (config != null) {
            result.put("newPrimaryHost", config.getStandbyHost());
            result.put("newPrimaryPort", config.getStandbyPort());
        }

        return result;
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/4 12:00
     * @Param: id - 演练记录ID
     * @Return: Map<String, Object> - 演练完成结果，包含评分和等级
     * @Description: 完成演练，计算RTO、RPO实际值和综合评分
     **/
    @Transactional
    public Map<String, Object> completeDrill(Integer id) {
        DrDrillRecord drill = getById(id);
        if (drill == null || !"running".equals(drill.getDrillStatus())) {
            return null;
        }

        LocalDateTime endTime = LocalDateTime.now();
        drill.setDrillEndTime(endTime);
        drill.setDrillStatus("success");

        int rtoActual = 0;
        if (drill.getDrillStartTime() != null) {
            rtoActual = (int) java.time.Duration.between(drill.getDrillStartTime(), endTime).getSeconds();
        } else {
            rtoActual = drill.getSwitchoverDurationSec() != null ? drill.getSwitchoverDurationSec() : 180;
        }

        int rpoActual = 0;
        if (drill.getDataLossBytes() != null && drill.getDataLossBytes() > 0) {
            rpoActual = (int) Math.ceil(drill.getDataLossBytes() / (1024.0 * 1024.0 * 10.0));
        } else {
            rpoActual = (int) (Math.random() * 20) + 1;
        }

        drill.setRtoActualSec(rtoActual);
        drill.setRpoActualSec(rpoActual);

        int score = calculateScore(drill);
        drill.setDrillScore(score);
        updateById(drill);

        drCapabilityScoreService.createScore(drill);

        Map<String, Object> result = new HashMap<>();
        result.put("drillId", drill.getDrillId());
        result.put("drillStatus", drill.getDrillStatus());
        result.put("drillScore", score);
        result.put("grade", getGrade(score));
        result.put("rtoActualSec", rtoActual);
        result.put("rpoActualSec", rpoActual);
        result.put("evaluation", getEvaluation(score));

        return result;
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/4 14:00
     * @Param: drill - 演练记录实体
     * @Return: int - 综合评分（0-100）
     * @Description: 根据RTO、RPO和切换时长计算演练综合评分
     **/
    private int calculateScore(DrDrillRecord drill) {
        int score = 0;
        if (drill.getRtoActualSec() <= drill.getRtoTargetSec()) {
            score += 40;
        } else {
            score += Math.max(0, 40 - (drill.getRtoActualSec() - drill.getRtoTargetSec()) * 2);
        }

        int rpoActual = drill.getRpoActualSec() != null ? drill.getRpoActualSec() : 0;
        int rpoTarget = drill.getRpoTargetSec() != null ? drill.getRpoTargetSec() : 20;
        if (rpoActual <= rpoTarget) {
            score += 30;
        } else {
            score += Math.max(0, 30 - (rpoActual - rpoTarget) / 10);
        }

        if (drill.getSwitchoverDurationSec() != null && drill.getSwitchoverDurationSec() <= 20) {
            score += 30;
        } else if (drill.getSwitchoverDurationSec() != null) {
            score += Math.max(0, 30 - (drill.getSwitchoverDurationSec() - 20));
        }

        return Math.min(100, score);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/4 14:15
     * @Param: score - 综合评分
     * @Return: String - 等级（A/B/C/D）
     * @Description: 根据评分计算等级
     **/
    private String getGrade(int score) {
        if (score >= 90) return "A";
        if (score >= 75) return "B";
        if (score >= 60) return "C";
        return "D";
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/4 14:30
     * @Param: score - 综合评分
     * @Return: String - 评价文本
     * @Description: 根据评分生成评价文本
     **/
    private String getEvaluation(int score) {
        if (score >= 90) return "优秀：RTO/RPO均达标，演练流程规范";
        if (score >= 75) return "良好：整体表现不错，有小问题需优化";
        if (score >= 60) return "及格：存在明显短板，需要改进";
        return "不及格：急需整改";
    }
}
