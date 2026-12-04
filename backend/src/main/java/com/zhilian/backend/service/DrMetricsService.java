package com.zhilian.backend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhilian.backend.entity.DrConfiguration;
import com.zhilian.backend.entity.DrMetrics;
import com.zhilian.backend.mapper.DrMetricsMapper;
import com.zhilian.backend.service.FaultSimulationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
     * @Author: zgj
     * @Date: 2026/12/2 14:00
     * @Description: 监控指标服务类，负责DR集群监控数据的查询和健康状态评估
     **/
@Service
public class DrMetricsService extends ServiceImpl<DrMetricsMapper, DrMetrics> {

    @Autowired
    private DrConfigurationService drConfigurationService;

    @Autowired
    private FaultSimulationService faultSimulationService;

    /**
     * @Author: zgj
     * @Date: 2026/12/2 14:15
     * @Param: configId - 集群配置ID
     * @Return: Map<String, Object> - 最新监控指标数据
     * @Description: 获取指定集群的最新监控指标（实时生成）
     **/
    public Map<String, Object> getLatestMetric(Integer configId) {
        DrMetrics metric = generateMockMetric(configId);
        save(metric);

        DrConfiguration config = drConfigurationService.getConfigById(configId);

        Map<String, Object> result = new HashMap<>();
        result.put("metricId", metric.getMetricId());
        result.put("configId", metric.getConfigId());
        if (config != null) {
            result.put("clusterName", config.getClusterName());
        }
        result.put("collectionTime", metric.getCollectionTime());
        result.put("primaryLsn", metric.getPrimaryLsn());
        result.put("standbyLsn", metric.getStandbyLsn());
        result.put("replicationLagBytes", metric.getReplicationLagBytes());
        result.put("replicationLagSec", metric.getReplicationLagSec());
        result.put("isPrimaryAlive", metric.getIsPrimaryAlive());
        result.put("isStandbyAlive", metric.getIsStandbyAlive());
        result.put("lastHeartbeat", metric.getLastHeartbeat());
        result.put("healthStatus", getHealthStatus(metric));

        return result;
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/2 14:30
     * @Param: configId - 集群配置ID, startTime - 开始时间, endTime - 结束时间
     * @Return: Map<String, Object> - 历史监控指标数据
     * @Description: 获取指定时间段内的历史监控指标
     **/
    public Map<String, Object> getHistoryMetrics(Integer configId, LocalDateTime startTime, LocalDateTime endTime) {
        List<DrMetrics> metrics = list(new LambdaQueryWrapper<DrMetrics>()
                .eq(DrMetrics::getConfigId, configId)
                .between(DrMetrics::getCollectionTime, startTime, endTime)
                .orderByAsc(DrMetrics::getCollectionTime));

        if (metrics.isEmpty()) {
            for (int i = 0; i < 10; i++) {
                DrMetrics metric = generateMockMetric(configId);
                metric.setCollectionTime(startTime.plusMinutes(i * 5));
                metrics.add(metric);
            }
        }

        DrConfiguration config = drConfigurationService.getConfigById(configId);

        Map<String, Object> result = new HashMap<>();
        result.put("configId", configId);
        if (config != null) {
            result.put("clusterName", config.getClusterName());
        }

        List<Map<String, Object>> metricList = new ArrayList<>();
        for (DrMetrics m : metrics) {
            Map<String, Object> mMap = new HashMap<>();
            mMap.put("collectionTime", m.getCollectionTime());
            mMap.put("replicationLagSec", m.getReplicationLagSec());
            mMap.put("isPrimaryAlive", m.getIsPrimaryAlive());
            metricList.add(mMap);
        }
        result.put("metrics", metricList);

        return result;
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/2 14:45
     * @Param: 无
     * @Return: List<Map<String, Object>> - 所有集群的最新状态
     * @Description: 获取所有集群的最新健康状态
     **/
    public List<Map<String, Object>> getAllClustersLatestStatus() {
        List<DrConfiguration> configs = drConfigurationService.getAllConfigs();
        List<Map<String, Object>> result = new ArrayList<>();

        for (DrConfiguration config : configs) {
            DrMetrics metric = getOne(new LambdaQueryWrapper<DrMetrics>()
                    .eq(DrMetrics::getConfigId, config.getConfigId())
                    .orderByDesc(DrMetrics::getCollectionTime)
                    .last("LIMIT 1"));

            if (metric == null) {
                metric = generateMockMetric(config.getConfigId());
                save(metric);
            }

            Map<String, Object> clusterStatus = new HashMap<>();
            clusterStatus.put("configId", config.getConfigId());
            clusterStatus.put("clusterName", config.getClusterName());
            clusterStatus.put("replicationLagSec", metric.getReplicationLagSec());
            clusterStatus.put("isPrimaryAlive", metric.getIsPrimaryAlive());
            clusterStatus.put("isStandbyAlive", metric.getIsStandbyAlive());
            clusterStatus.put("healthStatus", getHealthStatus(metric));

            result.add(clusterStatus);
        }

        return result;
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/2 15:00
     * @Param: configId - 集群配置ID
     * @Return: DrMetrics - 生成的模拟指标
     * @Description: 生成模拟监控指标数据（考虑故障状态）
     **/
    private DrMetrics generateMockMetric(Integer configId) {
        DrMetrics metric = new DrMetrics();
        metric.setConfigId(configId);
        metric.setCollectionTime(LocalDateTime.now());
        
        Map<String, Object> runningFault = faultSimulationService.getRunningFault(configId);
        
        if (runningFault != null) {
            String faultType = (String) runningFault.get("faultType");
            generateFaultMetric(metric, faultType);
        } else {
            generateNormalMetric(metric);
        }
        
        return metric;
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/8 16:30
     * @Param: metric - 监控指标实体
     * @Description: 生成正常状态下的监控指标
     **/
    private void generateNormalMetric(DrMetrics metric) {
        metric.setPrimaryLsn("0/" + (int)(Math.random() * 1000000));
        metric.setStandbyLsn("0/" + (int)(Math.random() * 1000000));
        metric.setReplicationLagBytes((long)(Math.random() * 1000));
        metric.setReplicationLagSec(java.math.BigDecimal.valueOf(Math.random() * 2));
        metric.setIsPrimaryAlive(true);
        metric.setIsStandbyAlive(true);
        metric.setLastHeartbeat(LocalDateTime.now());
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/8 16:40
     * @Param: metric - 监控指标实体, faultType - 故障类型
     * @Description: 根据故障类型生成异常监控指标
     **/
    private void generateFaultMetric(DrMetrics metric, String faultType) {
        switch (faultType) {
            case "power_outage":
                metric.setPrimaryLsn("0/0");
                metric.setStandbyLsn("0/" + (int)(Math.random() * 500000));
                metric.setReplicationLagBytes((long)(Math.random() * 500000));
                metric.setReplicationLagSec(java.math.BigDecimal.valueOf(30 + Math.random() * 60));
                metric.setIsPrimaryAlive(false);
                metric.setIsStandbyAlive(true);
                metric.setLastHeartbeat(LocalDateTime.now().minusMinutes(5));
                break;
            case "network_split":
                metric.setPrimaryLsn("0/" + (int)(Math.random() * 1000000));
                metric.setStandbyLsn("0/" + (int)(Math.random() * 500000));
                metric.setReplicationLagBytes((long)(Math.random() * 1000000));
                metric.setReplicationLagSec(java.math.BigDecimal.valueOf(10 + Math.random() * 30));
                metric.setIsPrimaryAlive(true);
                metric.setIsStandbyAlive(true);
                metric.setLastHeartbeat(LocalDateTime.now().minusMinutes(2));
                break;
            case "disk_io_high":
                metric.setPrimaryLsn("0/" + (int)(Math.random() * 1000000));
                metric.setStandbyLsn("0/" + (int)(Math.random() * 800000));
                metric.setReplicationLagBytes((long)(Math.random() * 500000));
                metric.setReplicationLagSec(java.math.BigDecimal.valueOf(5 + Math.random() * 15));
                metric.setIsPrimaryAlive(true);
                metric.setIsStandbyAlive(true);
                metric.setLastHeartbeat(LocalDateTime.now().minusSeconds(30));
                break;
            case "replication_lag":
                metric.setPrimaryLsn("0/" + (int)(Math.random() * 2000000));
                metric.setStandbyLsn("0/" + (int)(Math.random() * 500000));
                metric.setReplicationLagBytes((long)(Math.random() * 2000000));
                metric.setReplicationLagSec(java.math.BigDecimal.valueOf(60 + Math.random() * 120));
                metric.setIsPrimaryAlive(true);
                metric.setIsStandbyAlive(true);
                metric.setLastHeartbeat(LocalDateTime.now());
                break;
            case "lock_wait":
                metric.setPrimaryLsn("0/" + (int)(Math.random() * 1000000));
                metric.setStandbyLsn("0/" + (int)(Math.random() * 900000));
                metric.setReplicationLagBytes((long)(Math.random() * 100000));
                metric.setReplicationLagSec(java.math.BigDecimal.valueOf(3 + Math.random() * 10));
                metric.setIsPrimaryAlive(true);
                metric.setIsStandbyAlive(true);
                metric.setLastHeartbeat(LocalDateTime.now().minusSeconds(15));
                break;
            default:
                generateNormalMetric(metric);
        }
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/2 15:15
     * @Param: metric - 监控指标实体
     * @Return: String - 健康状态（healthy/warning/critical）
     * @Description: 根据监控指标评估集群健康状态
     **/
    private String getHealthStatus(DrMetrics metric) {
        if (!metric.getIsPrimaryAlive() || !metric.getIsStandbyAlive()) {
            return "critical";
        }
        if (metric.getReplicationLagSec() != null && metric.getReplicationLagSec().doubleValue() > 1) {
            return "warning";
        }
        return "healthy";
    }
}
