<template>
  <div class="scores-container">
    <!-- 页面头部 -->
    <PageHeader icon="🎯" title="能力评分">
      <template #actions>
        <div v-if="isAdmin" class="header-controls">
          <el-select v-model="selectedConfigId" placeholder="请选择集群" @change="loadData" class="tech-select" style="width: 200px">
            <el-option v-for="c in configs" :key="c.configId" :label="c.clusterName" :value="c.configId" />
          </el-select>
          <el-select v-model="selectedDrillId" placeholder="请选择演练" @change="loadScore" class="tech-select" style="width: 300px">
            <el-option v-for="d in filteredDrills" :key="d.drillId" :label="d.drillName" :value="d.drillId" />
          </el-select>
        </div>
      </template>
    </PageHeader>

    <!-- 评分数据卡片 -->
    <div class="content-card" v-if="score">
      <div class="card-header">
        <div class="header-left">
          <span class="header-icon">📊</span>
          <h3>评分详情</h3>
        </div>
        <div class="header-right">
          <div class="score-display" :class="getScoreClass(score.totalScore)">
            <span class="score-value">{{ score.totalScore }}</span>
            <span class="score-label">分</span>
          </div>
        </div>
      </div>

      <div class="score-content">
        <div class="score-overview">
          <div class="overview-item">
            <div class="overview-icon">📋</div>
            <div class="overview-info">
              <div class="overview-label">演练名称</div>
              <div class="overview-value">{{ score.drillName }}</div>
            </div>
          </div>
          <div class="overview-item">
            <div class="overview-icon">📅</div>
            <div class="overview-info">
              <div class="overview-label">评分日期</div>
              <div class="overview-value">{{ score.scoringDate }}</div>
            </div>
          </div>
          <div class="overview-item">
            <div class="overview-icon">🏆</div>
            <div class="overview-info">
              <div class="overview-label">等级评定</div>
              <div class="overview-value">
                <span class="grade-badge" :class="getGradeClass(score.grade)">{{ score.grade }}</span>
              </div>
            </div>
          </div>
        </div>

        <div class="score-metrics">
          <div class="metric-card">
            <div class="metric-header">
              <span class="metric-icon">⏱️</span>
              RTO达标率
            </div>
            <div class="metric-body">
              <div class="metric-value">{{ score.rtoComplianceRate }}%</div>
              <div class="progress-bar">
                <div class="progress-fill" :style="{ width: score.rtoComplianceRate + '%' }"></div>
              </div>
            </div>
          </div>
          <div class="metric-card">
            <div class="metric-header">
              <span class="metric-icon">💾</span>
              RPO达标率
            </div>
            <div class="metric-body">
              <div class="metric-value">{{ score.rpoComplianceRate }}%</div>
              <div class="progress-bar">
                <div class="progress-fill success" :style="{ width: score.rpoComplianceRate + '%' }"></div>
              </div>
            </div>
          </div>
          <div class="metric-card">
            <div class="metric-header">
              <span class="metric-icon">🔄</span>
              月演练次数
            </div>
            <div class="metric-body">
              <div class="metric-value">{{ score.drillFrequencyMonth }}次</div>
            </div>
          </div>
          <div class="metric-card">
            <div class="metric-header">
              <span class="metric-icon">⚡</span>
              平均切换耗时
            </div>
            <div class="metric-body">
              <div class="metric-value">{{ score.avgSwitchoverTimeSec }}秒</div>
            </div>
          </div>
          <div class="metric-card">
            <div class="metric-header">
              <span class="metric-icon">📦</span>
              备份覆盖率
            </div>
            <div class="metric-body">
              <div class="metric-value">{{ score.backupCoverageRate }}%</div>
              <div class="progress-bar">
                <div class="progress-fill info" :style="{ width: score.backupCoverageRate + '%' }"></div>
              </div>
            </div>
          </div>
          <div class="metric-card">
            <div class="metric-header">
              <span class="metric-icon">🌐</span>
              异地备份比例
            </div>
            <div class="metric-body">
              <div class="metric-value">{{ score.offsiteBackupRatio }}%</div>
              <div class="progress-bar">
                <div class="progress-fill warning" :style="{ width: score.offsiteBackupRatio + '%' }"></div>
              </div>
            </div>
          </div>
        </div>

        <!-- AI 评价按钮 -->
        <div class="ai-action">
          <el-button class="tech-button ai-btn" @click="handleAIEvaluate" :loading="evaluating">
            <span class="btn-icon">🤖</span>
            AI 智能评价
          </el-button>
        </div>

        <!-- AI 评价结果 -->
        <div class="ai-result-card" v-if="aiEvaluation">
          <div class="ai-header">
            <span class="ai-icon">🧠</span>
            <span class="ai-title">AI 智能评价结果</span>
          </div>
          <div class="ai-content" v-html="formatAIResponse(aiEvaluation)"></div>
        </div>

        <!-- 评价说明 -->
        <div class="evaluation-note" v-if="score.evaluation">
          <div class="note-icon">💡</div>
          <div class="note-content">{{ score.evaluation }}</div>
        </div>
      </div>
    </div>

    <!-- 无数据提示 -->
    <div class="content-card empty-card" v-else>
      <div class="empty-state">
        <span class="empty-icon">🎯</span>
        <p>暂无评分数据</p>
      </div>
    </div>

    <!-- 评分趋势图表 -->
    <div class="content-card chart-card">
      <div class="card-header">
        <div class="header-left">
          <span class="header-icon">📈</span>
          <h3>评分趋势</h3>
        </div>
      </div>
      <div class="chart-container">
        <div ref="chartRef" style="height: 400px"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import { getConfigs } from '@/api/config'
import { getDrills, getDrillDetail } from '@/api/drill'
import { getScoreByDrillId, getScoreTrend } from '@/api/score'
import { evaluateResponder } from '@/api/evaluation'
import PageHeader from '@/components/PageHeader.vue'

const configs = ref([])
const drills = ref([])
const selectedConfigId = ref(null)
const selectedDrillId = ref(null)
const score = ref(null)
const chartRef = ref(null)
const user = ref(JSON.parse(localStorage.getItem('user') || '{}'))
const evaluating = ref(false)
const aiEvaluation = ref('')
let chart = null

const isAdmin = computed(() => user.value?.role === 'admin')

const filteredDrills = computed(() => {
  if (isAdmin.value) {
    return drills.value
  }
  const userName = user.value?.username || user.value?.realName
  return drills.value.filter(drill => {
    return drill.assignee === userName || drill.assignee === user.value?.username
  })
})

const loadData = async () => {
  try {
    const [configRes, drillRes] = await Promise.all([
      getConfigs(),
      getDrills()
    ])
    configs.value = configRes.data || []
    drills.value = drillRes.data || []
    
    if (isAdmin.value) {
      if (configs.value.length > 0 && !selectedConfigId.value) {
        selectedConfigId.value = configs.value[0].configId
      }
      if (filteredDrills.value.length > 0 && !selectedDrillId.value) {
        selectedDrillId.value = filteredDrills.value[0].drillId
        await loadScore()
      }
    } else {
      if (filteredDrills.value.length > 0) {
        selectedDrillId.value = filteredDrills.value[0].drillId
        await loadScore()
      }
    }
    
    try {
      let trendRes
      if (isAdmin.value && selectedConfigId.value) {
        trendRes = await getScoreTrend(selectedConfigId.value)
      } else if (!isAdmin.value) {
        const userName = user.value?.username || user.value?.realName
        trendRes = await getScoreTrend(null, userName)
      }
      
      if (trendRes) {
        nextTick(() => {
          renderChart(trendRes.data.trend || [])
        })
      }
    } catch (error) {
      console.warn('加载趋势数据失败:', error)
    }
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const loadScore = async () => {
  if (!selectedDrillId.value) return
  
  try {
    const res = await getScoreByDrillId(selectedDrillId.value)
    score.value = res.data
  } catch (error) {
    ElMessage.error('加载评分失败')
  }
}

const renderChart = (data) => {
  if (!chartRef.value) return
  
  if (chart) {
    chart.dispose()
  }
  
  chart = echarts.init(chartRef.value)
  
  const option = {
    backgroundColor: 'transparent',
    title: {
      text: '评分趋势',
      textStyle: {
        color: '#a0b0c0',
        fontFamily: 'Rajdhani, sans-serif'
      }
    },
    tooltip: {
      trigger: 'axis',
      backgroundColor: '#1a1f2e',
      borderColor: '#00d4ff',
      textStyle: { color: '#e0e0e0' }
    },
    xAxis: {
      type: 'category',
      data: data.map(d => d.drillDate),
      axisLine: { lineStyle: { color: '#3a4a5a' } },
      axisLabel: { color: '#8a9aa0' }
    },
    yAxis: {
      type: 'value',
      name: '分数',
      min: 0,
      max: 100,
      nameTextStyle: { color: '#8a9aa0' },
      axisLine: { lineStyle: { color: '#3a4a5a' } },
      axisLabel: { color: '#8a9aa0' },
      splitLine: { lineStyle: { color: '#2a3a4a' } }
    },
    series: [{
      name: '评分',
      type: 'line',
      data: data.map(d => d.totalScore),
      smooth: true,
      lineStyle: { color: '#00d4ff', width: 2 },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(0, 212, 255, 0.3)' },
            { offset: 1, color: 'rgba(0, 212, 255, 0.05)' }
          ]
        }
      },
      itemStyle: { color: '#00d4ff' },
      markLine: {
        data: [{ type: 'average', name: '平均值' }],
        lineStyle: { color: '#ffaa00' }
      }
    }]
  }
  
  chart.setOption(option)
}

const getScoreClass = (score) => {
  if (score >= 90) return 'score-excellent'
  if (score >= 75) return 'score-good'
  if (score >= 60) return 'score-average'
  return 'score-poor'
}

const getGradeClass = (grade) => {
  const map = { A: 'grade-a', B: 'grade-b', C: 'grade-c', D: 'grade-d' }
  return map[grade] || 'grade-c'
}

const handleAIEvaluate = async () => {
  if (!selectedDrillId.value) {
    ElMessage.warning('请先选择一个演练')
    return
  }

  evaluating.value = true
  aiEvaluation.value = ''

  try {
    const detailRes = await getDrillDetail(selectedDrillId.value)

    const evaluationData = {
      userName: detailRes.data?.drillInfo?.assignee || user.value?.realName || user.value?.username,
      role: user.value?.role === 'admin' ? '系统管理员' : '应急响应人员',
      drillHistory: [{
        drillName: score.value?.drillName,
        drillDate: score.value?.scoringDate,
        totalScore: score.value?.totalScore,
        grade: score.value?.grade,
        rtoComplianceRate: score.value?.rtoComplianceRate,
        rpoComplianceRate: score.value?.rpoComplianceRate,
        avgSwitchoverTimeSec: score.value?.avgSwitchoverTimeSec,
        drillFrequencyMonth: score.value?.drillFrequencyMonth,
        backupCoverageRate: score.value?.backupCoverageRate,
        offsiteBackupRatio: score.value?.offsiteBackupRatio,
        evaluation: score.value?.evaluation
      }],
      taskHistory: detailRes.data?.tasks?.map(task => ({
        taskType: task.taskTypeName,
        assignedTo: task.assignedTo,
        responseTimeSec: task.responseTimeSec,
        taskStatus: task.taskStatus,
        taskResult: task.taskResult
      })) || [],
      capabilityScore: score.value
    }

    const res = await evaluateResponder(evaluationData)

    if (res.code === 200) {
      aiEvaluation.value = res.data
      ElMessage.success('AI 评价生成成功')
    } else {
      ElMessage.error(res.msg || '评价生成失败')
    }
  } catch (error) {
    console.error('AI 评价失败', error)
    ElMessage.error('AI 评价失败，请检查后端服务是否配置了 DeepSeek API Key')
  } finally {
    evaluating.value = false
  }
}

const formatAIResponse = (text) => {
  if (!text) return ''
  return text
    .replace(/\n/g, '<br>')
    .replace(/\*\*(.+?)\*\*/g, '<strong style="color: #00d4ff">$1</strong>')
    .replace(/1\./g, '<br><strong>1.</strong>')
    .replace(/2\./g, '<br><strong>2.</strong>')
    .replace(/3\./g, '<br><strong>3.</strong>')
    .replace(/4\./g, '<br><strong>4.</strong>')
    .replace(/5\./g, '<br><strong>5.</strong>')
}

onMounted(() => {
  loadData()
  window.addEventListener('resize', () => chart?.resize())
})
</script>

<style scoped>
.scores-container {
  padding: 0;
  position: relative;
  z-index: 1;
}

.header-controls {
  display: flex;
  gap: 12px;
}

/* 内容卡片 */
.content-card {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 24px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px;
  border-bottom: 1px solid var(--border-color);
  background: var(--bg-secondary);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-icon {
  font-size: 24px;
}

.card-header h3 {
  font-family: var(--font-tech);
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
  letter-spacing: 1px;
}

/* 评分显示 */
.score-display {
  display: flex;
  align-items: baseline;
  gap: 4px;
  padding: 12px 24px;
  border-radius: 12px;
}

.score-value {
  font-family: var(--font-tech);
  font-size: 32px;
  font-weight: 700;
}

.score-label {
  font-size: 14px;
  opacity: 0.8;
}

.score-excellent {
  background: var(--success-glow);
  color: var(--success-color);
  border: 1px solid var(--success-color);
}

.score-good {
  background: var(--primary-glow);
  color: var(--primary-color);
  border: 1px solid var(--primary-color);
}

.score-average {
  background: var(--warning-glow);
  color: var(--warning-color);
  border: 1px solid var(--warning-color);
}

.score-poor {
  background: var(--danger-glow);
  color: var(--danger-color);
  border: 1px solid var(--danger-color);
}

/* 评分内容 */
.score-content {
  padding: 24px;
}

.score-overview {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.overview-item {
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  transition: all 0.3s ease;
}

.overview-item:hover {
  border-color: var(--primary-color);
  box-shadow: var(--shadow-glow);
}

.overview-icon {
  font-size: 32px;
}

.overview-info {
  flex: 1;
}

.overview-label {
  font-size: 12px;
  color: var(--text-muted);
  text-transform: uppercase;
  letter-spacing: 1px;
  margin-bottom: 6px;
}

.overview-value {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

/* 等级徽章 */
.grade-badge {
  padding: 6px 16px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 700;
}

.grade-a {
  background: var(--success-glow);
  color: var(--success-color);
  border: 1px solid var(--success-color);
}

.grade-b {
  background: var(--primary-glow);
  color: var(--primary-color);
  border: 1px solid var(--primary-color);
}

.grade-c {
  background: var(--warning-glow);
  color: var(--warning-color);
  border: 1px solid var(--warning-color);
}

.grade-d {
  background: var(--danger-glow);
  color: var(--danger-color);
  border: 1px solid var(--danger-color);
}

/* 评分指标 */
.score-metrics {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.metric-card {
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 20px;
  transition: all 0.3s ease;
}

.metric-card:hover {
  border-color: var(--primary-color);
  transform: translateY(-2px);
}

.metric-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: var(--text-secondary);
  margin-bottom: 12px;
}

.metric-icon {
  font-size: 16px;
}

.metric-body {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.metric-value {
  font-family: var(--font-tech);
  font-size: 24px;
  font-weight: 700;
  color: var(--primary-color);
}

/* 进度条 */
.progress-bar {
  height: 8px;
  background: var(--bg-card);
  border-radius: 4px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: var(--gradient-primary);
  border-radius: 4px;
  transition: width 1s ease;
  position: relative;
}

.progress-fill::after {
  content: '';
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  animation: shimmer 2s infinite;
}

@keyframes shimmer {
  0% { transform: translateX(-100%); }
  100% { transform: translateX(100%); }
}

.progress-fill.success { background: linear-gradient(135deg, #00ff88 0%, #00cc66 100%); }
.progress-fill.warning { background: var(--gradient-warning); }
.progress-fill.info { background: linear-gradient(135deg, #00d4ff 0%, #00aaff 100%); }

/* AI 评价 */
.ai-action {
  text-align: center;
  margin-bottom: 24px;
}

.ai-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.btn-icon {
  font-size: 18px;
}

.ai-result-card {
  background: var(--bg-secondary);
  border: 1px solid var(--primary-color);
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 24px;
}

.ai-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.ai-icon {
  font-size: 24px;
}

.ai-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--primary-color);
}

.ai-content {
  color: var(--text-secondary);
  line-height: 1.8;
  font-size: 14px;
}

/* 评价说明 */
.evaluation-note {
  display: flex;
  gap: 12px;
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 16px;
}

.note-icon {
  font-size: 20px;
}

.note-content {
  color: var(--text-secondary);
  font-size: 14px;
  line-height: 1.6;
}

/* 图表容器 */
.chart-container {
  padding: 24px;
}

/* 空状态 */
.empty-card {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
}

.empty-state {
  text-align: center;
  padding: 60px;
  color: var(--text-muted);
}

.empty-icon {
  font-size: 64px;
  display: block;
  margin-bottom: 20px;
  opacity: 0.5;
}

.empty-state p {
  font-size: 16px;
}

/* 响应式 */
@media (max-width: 768px) {
  .score-overview {
    grid-template-columns: 1fr;
  }

  .score-metrics {
    grid-template-columns: 1fr;
  }

  .header-controls {
    flex-direction: column;
    gap: 8px;
  }
}
</style>