<template>
  <div class="metrics-container">
    <!-- 页面头部 -->
    <PageHeader icon="📊" title="监控指标">
      <template #actions>
        <el-select v-model="selectedConfigId" placeholder="请选择集群" @change="handleConfigChange" class="tech-select" style="width: 200px">
          <el-option v-for="c in configs" :key="c.configId" :label="c.clusterName" :value="c.configId" />
        </el-select>
        <el-button class="tech-button" @click="loadData">
          <span class="btn-icon">🔄</span>
          刷新
        </el-button>
      </template>
    </PageHeader>

    <!-- 监控数据卡片 -->
    <div class="content-card" v-if="latestMetric">
      <div class="card-header">
        <div class="header-left">
          <span class="header-icon">📈</span>
          <h3>集群状态概览</h3>
        </div>
        <div class="header-right">
          <span class="live-indicator">
            <span class="pulse"></span>
            实时监控
          </span>
        </div>
      </div>

      <div class="metric-content">
        <div class="metric-overview">
          <div class="overview-item">
            <div class="overview-icon">🏢</div>
            <div class="overview-info">
              <div class="overview-label">集群名称</div>
              <div class="overview-value">{{ latestMetric.clusterName }}</div>
            </div>
          </div>
          <div class="overview-item">
            <div class="overview-icon">📅</div>
            <div class="overview-info">
              <div class="overview-label">采集时间</div>
              <div class="overview-value">{{ latestMetric.collectionTime }}</div>
            </div>
          </div>
          <div class="overview-item">
            <div class="overview-icon">🎯</div>
            <div class="overview-info">
              <div class="overview-label">健康状态</div>
              <div class="overview-value">
                <span class="status-badge" :class="getHealthClass(latestMetric.healthStatus)">
                  <span class="status-dot"></span>
                  {{ getHealthStatusText(latestMetric.healthStatus) }}
                </span>
              </div>
            </div>
          </div>
        </div>

        <div class="metric-details">
          <div class="detail-card">
            <div class="detail-header">
              <span class="detail-icon">🔵</span>
              主库状态
            </div>
            <div class="detail-body">
              <span class="status-mini" :class="latestMetric.isPrimaryAlive ? 'status-online' : 'status-offline'">
                <span class="mini-dot"></span>
                {{ latestMetric.isPrimaryAlive ? '在线' : '离线' }}
              </span>
            </div>
          </div>
          <div class="detail-card">
            <div class="detail-header">
              <span class="detail-icon">🟢</span>
              备库状态
            </div>
            <div class="detail-body">
              <span class="status-mini" :class="latestMetric.isStandbyAlive ? 'status-online' : 'status-offline'">
                <span class="mini-dot"></span>
                {{ latestMetric.isStandbyAlive ? '在线' : '离线' }}
              </span>
            </div>
          </div>
          <div class="detail-card">
            <div class="detail-header">
              <span class="detail-icon">⏱️</span>
              复制延迟
            </div>
            <div class="detail-body">
              <span class="delay-value">{{ latestMetric.replicationLagSec }}</span>
              <span class="delay-unit">秒</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 无数据提示 -->
    <div class="content-card empty-card" v-else>
      <div class="empty-state">
        <span class="empty-icon">📊</span>
        <p>请选择集群查看监控数据</p>
      </div>
    </div>

    <!-- 趋势图表 -->
    <div class="content-card chart-card" v-if="selectedConfigId">
      <div class="card-header">
        <div class="header-left">
          <span class="header-icon">📉</span>
          <h3>复制延迟趋势</h3>
        </div>
      </div>
      <div class="chart-container">
        <div ref="chartRef" style="height: 400px"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import { getAllClustersStatus, getLatestMetric, getHistoryMetrics } from '@/api/metrics'
import { getConfigs } from '@/api/config'
import PageHeader from '@/components/PageHeader.vue'

const configs = ref([])
const selectedConfigId = ref(null)
const latestMetric = ref(null)
const chartRef = ref(null)
let chart = null
let refreshTimer = null
const chartOption = ref(null)
const chartData = ref([])
let lastHealthStatus = ''

const loadData = async () => {
  try {
    if (!selectedConfigId.value) {
      const [clusterRes, configRes] = await Promise.all([
        getAllClustersStatus(),
        getConfigs()
      ])
      configs.value = configRes.data || []
      
      if (configs.value.length > 0 && !selectedConfigId.value) {
        selectedConfigId.value = configs.value[0].configId
      }
    }
    
    if (selectedConfigId.value) {
      const metricRes = await getLatestMetric(selectedConfigId.value)
      latestMetric.value = metricRes.data
      
      const currentHealth = metricRes.data.healthStatus
      
      if (lastHealthStatus === 'critical' && currentHealth !== 'critical') {
        chartData.value = []
      }
      lastHealthStatus = currentHealth
      
      if (chartData.value.length === 0) {
        const end = new Date()
        const start = new Date(end.getTime() - 24 * 3600 * 1000)
        const historyRes = await getHistoryMetrics(
          selectedConfigId.value,
          formatDate(start),
          formatDate(end)
        )
        chartData.value = historyRes.data.metrics || []
      } else {
        const newDataPoint = {
          collectionTime: metricRes.data.collectionTime,
          replicationLagSec: metricRes.data.replicationLagSec
        }
        chartData.value.push(newDataPoint)
        if (chartData.value.length > 50) {
          chartData.value.shift()
        }
      }
      
      nextTick(() => {
        updateChart(chartData.value)
      })
    }
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const handleConfigChange = () => {
  if (chart) {
    chart.dispose()
    chart = null
  }
  loadData()
}

const formatDate = (date) => {
  const pad = n => n.toString().padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
}

const initChart = () => {
  if (!chartRef.value || chart) return
  
  chart = echarts.init(chartRef.value)
  
  chartOption.value = {
    backgroundColor: 'transparent',
    grid: {
      left: '10%',
      right: '10%',
      top: '15%',
      bottom: '25%'
    },
    title: {
      text: '复制延迟趋势',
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
      data: [],
      axisLine: { lineStyle: { color: '#3a4a5a' } },
      axisLabel: { 
        color: '#8a9aa0', 
        rotate: 45,
        fontSize: 11
      }
    },
    yAxis: {
      type: 'value',
      name: '延迟(秒)',
      nameTextStyle: { color: '#8a9aa0' },
      axisLine: { lineStyle: { color: '#3a4a5a' } },
      axisLabel: { color: '#8a9aa0' },
      splitLine: { lineStyle: { color: '#2a3a4a' } }
    },
    series: [{
      name: '复制延迟',
      type: 'line',
      data: [],
      smooth: true,
      lineStyle: {
        color: '#00d4ff',
        width: 2
      },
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
      itemStyle: { color: '#00d4ff' }
    }]
  }
  
  chart.setOption(chartOption.value)
}

const updateChart = (data) => {
  if (!chart) {
    initChart()
  }
  
  if (!chart) return
  
  const times = data.map(d => d.collectionTime)
  const values = data.map(d => d.replicationLagSec)
  
  chart.setOption({
    xAxis: {
      data: times
    },
    series: [{
      data: values
    }]
  })
}

const getHealthClass = (status) => {
  const map = {
    healthy: 'status-healthy',
    warning: 'status-warning',
    critical: 'status-critical'
  }
  return map[status] || 'status-unknown'
}

const getHealthStatusText = (status) => {
  const map = { healthy: '健康', warning: '警告', critical: '异常' }
  return map[status] || status
}

onMounted(() => {
  loadData()
  window.addEventListener('resize', () => chart?.resize())
  refreshTimer = setInterval(() => {
    if (selectedConfigId.value) {
      loadData()
    }
  }, 2000)
})

onUnmounted(() => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
  }
  chart?.dispose()
})
</script>

<style scoped>
.metrics-container {
  padding: 0;
  position: relative;
  z-index: 1;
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

.live-indicator {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: var(--success-color);
  font-weight: 500;
}

.pulse {
  width: 8px;
  height: 8px;
  background: var(--success-color);
  border-radius: 50%;
  animation: pulse-animation 1.5s ease-in-out infinite;
}

@keyframes pulse-animation {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.5; transform: scale(1.2); }
}

/* 监控内容 */
.metric-content {
  padding: 24px;
}

.metric-overview {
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

/* 状态徽章 */
.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 6px 16px;
  border-radius: 12px;
  font-size: 13px;
  font-weight: 600;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  animation: status-pulse 2s ease-in-out infinite;
}

@keyframes status-pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.status-healthy {
  background: var(--success-glow);
  color: var(--success-color);
  border: 1px solid var(--success-color);
}
.status-healthy .status-dot { background: var(--success-color); }

.status-warning {
  background: var(--warning-glow);
  color: var(--warning-color);
  border: 1px solid var(--warning-color);
}
.status-warning .status-dot { background: var(--warning-color); }

.status-critical {
  background: var(--danger-glow);
  color: var(--danger-color);
  border: 1px solid var(--danger-color);
}
.status-critical .status-dot { background: var(--danger-color); }

/* 详情卡片 */
.metric-details {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.detail-card {
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 20px;
  transition: all 0.3s ease;
}

.detail-card:hover {
  border-color: var(--primary-color);
  transform: translateY(-2px);
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: var(--text-secondary);
  margin-bottom: 12px;
}

.detail-icon {
  font-size: 16px;
}

.detail-body {
  display: flex;
  align-items: center;
  gap: 8px;
}

/* 小状态标签 */
.status-mini {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
}

.mini-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.status-online {
  background: var(--success-glow);
  color: var(--success-color);
  border: 1px solid var(--success-color);
}
.status-online .mini-dot { background: var(--success-color); }

.status-offline {
  background: var(--danger-glow);
  color: var(--danger-color);
  border: 1px solid var(--danger-color);
}
.status-offline .mini-dot { background: var(--danger-color); }

.delay-value {
  font-family: var(--font-tech);
  font-size: 24px;
  font-weight: 700;
  color: var(--primary-color);
}

.delay-unit {
  font-size: 14px;
  color: var(--text-secondary);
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
  .metric-overview {
    grid-template-columns: 1fr;
  }

  .metric-details {
    grid-template-columns: 1fr;
  }
}
</style>