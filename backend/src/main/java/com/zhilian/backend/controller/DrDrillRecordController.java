package com.zhilian.backend.controller;

import com.zhilian.backend.common.Result;
import com.zhilian.backend.dto.StartDrillRequest;
import com.zhilian.backend.service.DrDrillRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @Author: zgj
 * @Date: 2026/12/5 10:15
 * @Description: 演练记录控制器，提供演练的创建、查询、执行和完成接口
 **/
@RestController
@RequestMapping("/api/dr/drills")
@CrossOrigin(origins = "*")
public class DrDrillRecordController {

    @Autowired
    private DrDrillRecordService drDrillRecordService;

    /**
     * @Author: zgj
     * @Date: 2026/12/5 10:30
     * @Param: 无
     * @Return: Result<List<Map<String, Object>>> - 演练列表结果
     * @Description: 获取所有演练记录列表，包含详细信息
     **/
    @GetMapping
    public Result<List<Map<String, Object>>> getAllDrills() {
        return Result.success(drDrillRecordService.getDrillListWithDetails());
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/5 10:45
     * @Param: id - 演练记录ID
     * @Return: Result<Map<String, Object>> - 演练详情结果
     * @Description: 根据ID获取演练详情
     **/
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getDrillById(@PathVariable Integer id) {
        Map<String, Object> drill = drDrillRecordService.getDrillDetail(id);
        if (drill == null) {
            return Result.error("演练不存在");
        }
        return Result.success(drill);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/5 11:00
     * @Param: request - 开始演练请求参数
     * @Return: Result<Map<String, Object>> - 演练创建结果
     * @Description: 创建并启动演练（管理员发布任务）
     **/
    @PostMapping("/start")
    public Result<Map<String, Object>> startDrill(@RequestBody StartDrillRequest request) {
        Map<String, Object> result = drDrillRecordService.startDrill(request);
        if (result == null) {
            return Result.error("开始演练失败");
        }
        return Result.success(result);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/5 11:15
     * @Param: id - 演练记录ID
     * @Return: Result<Map<String, Object>> - 演练执行结果
     * @Description: 应急响应人员开始执行演练，启动计时
     **/
    @PostMapping("/{id}/execute")
    public Result<Map<String, Object>> startDrillExecution(@PathVariable Integer id) {
        Map<String, Object> result = drDrillRecordService.startDrillExecution(id);
        if (result == null) {
            return Result.error("开始演练失败");
        }
        return Result.success(result);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/5 11:30
     * @Param: id - 演练记录ID
     * @Return: Result<Map<String, Object>> - 切换执行结果
     * @Description: 执行故障切换操作，记录切换时长
     **/
    @PostMapping("/{id}/failover")
    public Result<Map<String, Object>> executeFailover(@PathVariable Integer id) {
        Map<String, Object> result = drDrillRecordService.executeFailover(id);
        if (result == null) {
            return Result.error("执行切换失败");
        }
        return Result.success(result);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/5 11:45
     * @Param: id - 演练记录ID
     * @Return: Result<Map<String, Object>> - 演练完成结果
     * @Description: 完成演练，计算RTO、RPO和评分
     **/
    @PostMapping("/{id}/complete")
    public Result<Map<String, Object>> completeDrill(@PathVariable Integer id) {
        Map<String, Object> result = drDrillRecordService.completeDrill(id);
        if (result == null) {
            return Result.error("完成演练失败");
        }
        return Result.success(result);
    }
}
