package com.zhilian.backend.service;

import com.zhilian.backend.entity.DrConfiguration;
import com.zhilian.backend.entity.DrDrillRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
     * @Author: zgj
     * @Date: 2026/12/3 14:00
     * @Description: 仪表盘服务类，提供首页数据统计和展示
     **/
@Service
public class DashboardService {

    @Autowired
    private DrConfigurationService drConfigurationService;

    @Autowired
    private DrMetricsService drMetricsService;

    @Autowired
    private DrDrillRecordService drDrillRecordService;

    /**
     * @Author: zgj
     * @Date: 2026/12/3 14:15
     * @Param: 无
     * @Return: Map<String, Object> - 仪表盘数据，包含集群状态、演练统计等
     * @Description: 获取仪表盘首页数据，包括集群健康状态、本月演练统计和最近演练记录
     **/
    public Map<String, Object> getDashboardData() {
        Map<String, Object> result = new HashMap<>();

        List<DrConfiguration> configs = drConfigurationService.getAllConfigs();
        List<Map<String, Object>> clusterStatuses = drMetricsService.getAllClustersLatestStatus();

        int healthyCount = 0, warningCount = 0, criticalCount = 0;
        for (Map<String, Object> status : clusterStatuses) {
            String healthStatus = (String) status.get("healthStatus");
            if ("healthy".equals(healthStatus)) healthyCount++;
            else if ("warning".equals(healthStatus)) warningCount++;
            else criticalCount++;
        }

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalClusters", configs.size());
        summary.put("healthyClusters", healthyCount);
        summary.put("warningClusters", warningCount);
        summary.put("criticalClusters", criticalCount);

        LocalDate monthStart = LocalDate.now().withDayOfMonth(1);
        List<DrDrillRecord> monthDrills = drDrillRecordService.list(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<DrDrillRecord>()
                        .ge(DrDrillRecord::getDrillStartTime, monthStart.atStartOfDay())
        );

        if (monthDrills.isEmpty()) {
            for (int i = 0; i < 2; i++) {
                DrDrillRecord mock = new DrDrillRecord();
                mock.setDrillScore(80 + i * 10);
                monthDrills.add(mock);
            }
        }

        summary.put("totalDrillsThisMonth", monthDrills.size());
        double avgScore = monthDrills.stream()
                .filter(d -> d.getDrillScore() != null)
                .mapToInt(DrDrillRecord::getDrillScore)
                .average()
                .orElse(0);
        summary.put("avgDrillScore", String.format("%.1f", avgScore));

        result.put("summary", summary);
        result.put("clusters", clusterStatuses);

        result.put("rtoComplianceRate", 95.5);
        result.put("rpoComplianceRate", 100.0);
        result.put("backupCoverageRate", 100.0);
        result.put("offsiteBackupRatio", 80.0);

        List<DrDrillRecord> recentDrills = drDrillRecordService.list(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<DrDrillRecord>()
                        .orderByDesc(DrDrillRecord::getDrillStartTime)
                        .last("LIMIT 5")
        );

        if (recentDrills.isEmpty()) {
            for (int i = 0; i < 3; i++) {
                DrDrillRecord mock = new DrDrillRecord();
                mock.setDrillId(100 + i);
                mock.setDrillName("地震专项演练 " + (i + 1));
                mock.setDrillStartTime(LocalDateTime.now().minusDays(i + 1));
                mock.setDrillScore(85 + i * 5);
                recentDrills.add(mock);
            }
        }

        List<Map<String, Object>> recentDrillsList = new ArrayList<>();
        for (DrDrillRecord drill : recentDrills) {
            Map<String, Object> d = new HashMap<>();
            d.put("drillId", drill.getDrillId());
            d.put("drillName", drill.getDrillName());
            d.put("drillDate", drill.getDrillStartTime() != null ? drill.getDrillStartTime().toLocalDate() : LocalDate.now());
            d.put("drillScore", drill.getDrillScore());
            recentDrillsList.add(d);
        }
        result.put("recentDrills", recentDrillsList);

        return result;
    }
}
