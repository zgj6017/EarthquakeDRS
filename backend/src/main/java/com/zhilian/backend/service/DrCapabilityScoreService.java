package com.zhilian.backend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhilian.backend.entity.DrCapabilityScore;
import com.zhilian.backend.entity.DrDrillRecord;
import com.zhilian.backend.mapper.DrCapabilityScoreMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Author: zgj
 * @Date: 2026/12/7 15:30
 * @Description: 能力评分服务类，负责演练评分的查询、创建和统计分析
 **/
@Service
public class DrCapabilityScoreService extends ServiceImpl<DrCapabilityScoreMapper, DrCapabilityScore> {

    @Autowired
    private DrDrillRecordService drDrillRecordService;

    /**
     * @Author: zgj
     * @Date: 2026/12/7 16:15
     * @Param: drillId - 演练记录ID
     * @Return: Map<String, Object> - 评分信息，包含各项得分和总分
     * @Description: 根据演练ID获取能力评分详情，如果评分不存在则创建新评分
     **/
    public Map<String, Object> getScoreByDrillId(Integer drillId) {
        DrCapabilityScore score = getOne(new LambdaQueryWrapper<DrCapabilityScore>()
                .eq(DrCapabilityScore::getDrillId, drillId)
                .last("LIMIT 1"));

        if (score == null) {
            DrDrillRecord drill = drDrillRecordService.getById(drillId);
            if (drill != null) {
                createScore(drill);
                score = getOne(new LambdaQueryWrapper<DrCapabilityScore>()
                        .eq(DrCapabilityScore::getDrillId, drillId)
                        .last("LIMIT 1"));
            }
        }

        if (score == null) {
            return null;
        }

        DrDrillRecord drill = drDrillRecordService.getById(drillId);

        Map<String, Object> result = new HashMap<>();
        result.put("scoreId", score.getScoreId());
        result.put("drillId", score.getDrillId());
        if (drill != null) {
            result.put("drillName", drill.getDrillName());
        }
        result.put("scoringDate", score.getScoringDate());
        result.put("rtoComplianceRate", score.getRtoComplianceRate());
        result.put("rpoComplianceRate", score.getRpoComplianceRate());
        result.put("drillFrequencyMonth", score.getDrillFrequencyMonth());
        result.put("avgSwitchoverTimeSec", score.getAvgSwitchoverTimeSec());
        result.put("backupCoverageRate", score.getBackupCoverageRate());
        result.put("offsiteBackupRatio", score.getOffsiteBackupRatio());
        result.put("totalScore", score.getTotalScore());
        result.put("grade", score.getGrade());
        result.put("evaluation", getEvaluation(score.getTotalScore()));

        return result;
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/7 17:00
     * @Param: configId - 集群配置ID（可选）, userName - 用户名（可选）
     * @Return: Map<String, Object> - 评分趋势数据
     * @Description: 获取评分趋势，支持按集群（管理员）或按用户（应急响应人员）查询
     **/
    public Map<String, Object> getScoreTrend(Integer configId, String userName) {
        List<DrDrillRecord> allDrills;
        
        // 如果提供了用户名，查询该用户参与的演练
        if (userName != null && !userName.isEmpty()) {
            allDrills = drDrillRecordService.list(new LambdaQueryWrapper<DrDrillRecord>()
                    .eq(DrDrillRecord::getAssignee, userName)
                    .orderByDesc(DrDrillRecord::getDrillStartTime));
        } else if (configId != null) {
            // 按集群ID查询（管理员模式）
            allDrills = drDrillRecordService.list(new LambdaQueryWrapper<DrDrillRecord>()
                    .eq(DrDrillRecord::getConfigId, configId)
                    .orderByDesc(DrDrillRecord::getDrillStartTime));
        } else {
            // 默认查询所有演练
            allDrills = drDrillRecordService.list(new LambdaQueryWrapper<DrDrillRecord>()
                    .orderByDesc(DrDrillRecord::getDrillStartTime));
        }

        // 如果没有数据，生成模拟数据
        if (allDrills.size() < 3) {
            for (int i = 0; i < 3; i++) {
                DrDrillRecord mockDrill = new DrDrillRecord();
                mockDrill.setDrillId(100 + i);
                mockDrill.setDrillName("演练" + (i + 1));
                mockDrill.setDrillStartTime(LocalDate.now().minusDays((i + 1) * 30).atStartOfDay());
                mockDrill.setDrillScore(70 + i * 10);
                allDrills.add(mockDrill);
            }
        }

        Map<String, Object> result = new HashMap<>();
        if (configId != null) {
            result.put("configId", configId);
            result.put("clusterName", "核心交易系统");
        } else if (userName != null) {
            result.put("userName", userName);
        }

        List<Map<String, Object>> trend = new ArrayList<>();
        for (DrDrillRecord drill : allDrills) {
            if (drill.getDrillScore() != null) {
                Map<String, Object> t = new HashMap<>();
                t.put("drillId", drill.getDrillId());
                t.put("drillName", drill.getDrillName());
                t.put("drillDate", drill.getDrillStartTime() != null ? drill.getDrillStartTime().toLocalDate() : LocalDate.now());
                t.put("totalScore", drill.getDrillScore());
                t.put("grade", getGrade(drill.getDrillScore()));
                trend.add(t);
            }
        }
        result.put("trend", trend);

        return result;
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/7 17:30
     * @Param: drill - 演练记录实体
     * @Return: 无
     * @Description: 根据演练记录创建能力评分记录
     **/
    public void createScore(DrDrillRecord drill) {
        DrCapabilityScore score = new DrCapabilityScore();
        score.setDrillId(drill.getDrillId());
        score.setScoringDate(LocalDate.now());

        boolean rtoPassed = drill.getRtoActualSec() != null && drill.getRtoActualSec() <= drill.getRtoTargetSec();
        boolean rpoPassed = drill.getRpoActualSec() != null && drill.getRpoActualSec() <= drill.getRpoTargetSec();

        score.setRtoComplianceRate(rtoPassed ? java.math.BigDecimal.valueOf(100) : java.math.BigDecimal.valueOf(80));
        score.setRpoComplianceRate(rpoPassed ? java.math.BigDecimal.valueOf(100) : java.math.BigDecimal.valueOf(80));
        score.setDrillFrequencyMonth(2);
        score.setAvgSwitchoverTimeSec(drill.getSwitchoverDurationSec() != null ?
                java.math.BigDecimal.valueOf(drill.getSwitchoverDurationSec()) : java.math.BigDecimal.valueOf(60));
        score.setBackupCoverageRate(java.math.BigDecimal.valueOf(100));
        score.setOffsiteBackupRatio(java.math.BigDecimal.valueOf(80));
        score.setTotalScore(drill.getDrillScore() != null ? drill.getDrillScore() : 85);
        score.setGrade(getGrade(score.getTotalScore()));

        save(score);
    }

    private String getGrade(Integer score) {
        if (score == null) return "C";
        if (score >= 90) return "A";
        if (score >= 75) return "B";
        if (score >= 60) return "C";
        return "D";
    }

    private String getEvaluation(Integer score) {
        if (score == null) return "暂无评价";
        if (score >= 90) return "优秀：RTO/RPO均达标，演练流程规范";
        if (score >= 75) return "良好：整体表现不错，有小问题需优化";
        if (score >= 60) return "及格：存在明显短板，需要改进";
        return "不及格：急需整改";
    }
}
