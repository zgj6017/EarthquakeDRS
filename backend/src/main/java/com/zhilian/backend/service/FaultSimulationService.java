package com.zhilian.backend.service;

import com.zhilian.backend.dto.SimulateFaultRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
     * @Author: zgj
     * @Date: 2026/12/4 09:30
     * @Description: 故障模拟服务类，负责模拟各种灾难场景下的故障
     **/
@Service
public class FaultSimulationService {

    private final Map<Integer, Map<String, Object>> simulations = new ConcurrentHashMap<>();
    private final Map<Integer, Thread> runningThreads = new ConcurrentHashMap<>();
    private final AtomicInteger idGenerator = new AtomicInteger(1);

    /**
     * @Author: zgj
     * @Date: 2026/12/4 09:45
     * @Param: request - 故障模拟请求
     * @Return: Map<String, Object> - 模拟结果
     * @Description: 启动故障模拟，支持多种故障类型
     **/
    public Map<String, Object> simulateFault(SimulateFaultRequest request) {
        int id = idGenerator.getAndIncrement();
        Map<String, Object> result = new HashMap<>();
        result.put("simulationId", id);
        result.put("configId", request.getConfigId());
        result.put("clusterName", request.getClusterName() != null ? request.getClusterName() : "集群" + request.getConfigId());
        result.put("faultType", request.getFaultType());
        result.put("faultTypeName", getFaultTypeName(request.getFaultType()));
        result.put("startTime", LocalDateTime.now());
        result.put("endTime", LocalDateTime.now().plusSeconds(request.getDurationSec()));
        result.put("durationSec", request.getDurationSec());
        result.put("simulationStatus", "pending");
        result.put("message", "故障模拟已启动");

        simulations.put(id, result);

        // 模拟异步执行
        Thread simThread = new Thread(() -> {
            try {
                Thread.sleep(1000);
                result.put("simulationStatus", "running");
                Thread.sleep(request.getDurationSec() * 1000L);
                if (!"completed".equals(result.get("simulationStatus"))) {
                    result.put("simulationStatus", "completed");
                    result.put("endTime", LocalDateTime.now());
                    result.put("message", "故障注入完成，已自动恢复");
                }
                runningThreads.remove(id);
            } catch (InterruptedException e) {
                result.put("simulationStatus", "completed");
                result.put("message", "故障模拟已手动停止");
                runningThreads.remove(id);
            }
        });
        
        runningThreads.put(id, simThread);
        simThread.start();

        return result;
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/4 10:00
     * @Param: simulationId - 模拟记录ID
     * @Return: Map<String, Object> - 停止结果
     * @Description: 停止故障模拟（真正中断线程）
     **/
    public Map<String, Object> stopSimulation(int simulationId) {
        Map<String, Object> simulation = simulations.get(simulationId);
        if (simulation == null) {
            return null;
        }
        simulation.put("simulationStatus", "completed");
        simulation.put("endTime", LocalDateTime.now());
        simulation.put("message", "故障模拟已手动停止");
        
        Thread thread = runningThreads.get(simulationId);
        if (thread != null) {
            thread.interrupt();
            runningThreads.remove(simulationId);
        }
        
        return simulation;
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/4 10:15
     * @Param: 无
     * @Return: List<Map<String, Object>> - 所有模拟记录
     * @Description: 获取所有故障模拟记录
     **/
    public List<Map<String, Object>> getAllSimulations() {
        return new ArrayList<>(simulations.values());
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/4 10:30
     * @Param: faultType - 故障类型代码
     * @Return: String - 故障类型中文名称
     * @Description: 将故障类型代码转换为中文名称
     **/
    private String getFaultTypeName(String faultType) {
        Map<String, String> typeNames = new HashMap<>();
        typeNames.put("power_outage", "主库断电");
        typeNames.put("network_split", "网络分区");
        typeNames.put("disk_io_high", "磁盘IO高负载");
        typeNames.put("replication_lag", "主从同步延迟");
        typeNames.put("lock_wait", "数据库锁等待");
        return typeNames.getOrDefault(faultType, faultType);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/8 16:00
     * @Param: configId - 集群配置ID
     * @Return: Map<String, Object> - 运行中的故障信息，无则返回null
     * @Description: 获取指定集群当前运行中的故障
     **/
    public Map<String, Object> getRunningFault(Integer configId) {
        for (Map<String, Object> simulation : simulations.values()) {
            if ("running".equals(simulation.get("simulationStatus")) && 
                configId.equals(simulation.get("configId"))) {
                return simulation;
            }
        }
        return null;
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/8 16:10
     * @Param: 无
     * @Return: List<Map<String, Object>> - 所有运行中的故障
     * @Description: 获取所有运行中的故障
     **/
    public List<Map<String, Object>> getAllRunningFaults() {
        List<Map<String, Object>> running = new ArrayList<>();
        for (Map<String, Object> simulation : simulations.values()) {
            if ("running".equals(simulation.get("simulationStatus"))) {
                running.add(simulation);
            }
        }
        return running;
    }
}
