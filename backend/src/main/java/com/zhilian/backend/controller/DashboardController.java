package com.zhilian.backend.controller;

import com.zhilian.backend.common.Result;
import com.zhilian.backend.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
     * @Author: zgj
     * @Date: 2026/12/3 14:30
     * @Description: 仪表盘控制器，提供首页数据统计接口
     **/
@RestController
@RequestMapping("/api/dr/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    /**
     * @Author: zgj
     * @Date: 2026/12/3 14:45
     * @Param: 无
     * @Return: Result<Map<String, Object>> - 仪表盘数据
     * @Description: 获取仪表盘首页数据，包括集群状态、演练统计等
     **/
    @GetMapping
    public Result<Map<String, Object>> getDashboardData() {
        return Result.success(dashboardService.getDashboardData());
    }
}
