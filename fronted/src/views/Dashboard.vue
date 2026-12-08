<template>
  <div class="dashboard-container">
    <!-- 统计卡片区 -->
    <div class="stats-grid">
      <div class="stat-card stat-primary">
        <div class="stat-icon">🏢</div>
        <div class="stat-content">
          <div class="stat-value">{{ summary.totalClusters || 0 }}</div>
          <div class="stat-label">集群总数</div>
        </div>
        <div class="stat-decoration"></div>
      </div>

      <div class="stat-card stat-success">
        <div class="stat-icon">✅</div>
        <div class="stat-content">
          <div class="stat-value">{{ summary.healthyClusters || 0 }}</div>
          <div class="stat-label">健康集群</div>
        </div>
        <div class="stat-decoration"></div>
      </div>

      <div class="stat-card stat-warning">
        <div class="stat-icon">📅</div>
        <div class="stat-content">
          <div class="stat-value">{{ summary.totalDrillsThisMonth || 0 }}</div>
          <div class="stat-label">本月演练</div>
        </div>
        <div class="stat-decoration"></div>
      </div>

      <div class="stat-card stat-info">
        <div class="stat-icon">🎯</div>
        <div class="stat-content">
          <div class="stat-value">{{ summary.avgDrillScore || 0 }}</div>
          <div class="stat-label">平均分数</div>
        </div>
        <div class="stat-decoration"></div>
      </div>
    </div>

    <!-- 主要内容区 -->
    <div class="main-content">
      <!-- 左侧 - 集群状态 -->
      <div class="content-card cluster-status">
        <div class="card-header">
          <div class="header-left">
            <span class="header-icon">📊</span>
            <h3>集群健康监控</h3>
          </div>
          <div class="header-right">
            <span class="live-indicator">
              <span class="pulse"></span>
              实时监控
            </span>
          </div>
        </div>

        <div class="cluster-list">
          <div v-for="cluster in clusters" :key="cluster.configId" class="cluster-item">
            <div class="cluster-header">
              <div class="cluster-name">
                <span class="cluster-icon">🏢</span>
                {{ cluster.clusterName }}
              </div>
              <div class="cluster-status-badge" :class="getHealthClass(cluster.healthStatus)">
                <span class="status-dot"></span>
                {{ getHealthStatusText(cluster.healthStatus) }}
              </div>
            </div>

            <div class="cluster-metrics">
              <div class="metric-item">
                <span class="metric-label">主库</span>
                <span class="metric-value" :class="cluster.isPrimaryAlive ? 'success' : 'danger'">
                  {{ cluster.isPrimaryAlive ? '● 在线' : '● 离线' }}
                </span>
              </div>
              <div class="metric-item">
                <span class="metric-label">备库</span>
                <span class="metric-value" :class="cluster.isStandbyAlive ? 'success' : 'danger'">
                  {{ cluster.isStandbyAlive ? '● 在线' : '● 离线' }}
                </span>
              </div>
              <div class="metric-item">
                <span class="metric-label">延迟</span>
                <span class="metric-value">{{ cluster.replicationLagSec || 0 }}s</span>
              </div>
            </div>
          </div>

          <div v-if="clusters.length === 0" class="empty-state">
            <span class="empty-icon">📭</span>
            <p>暂无集群数据</p>
          </div>
        </div>
      </div>

      <!-- 右侧 - 达标率 -->
      <div class="content-card compliance-rate">
        <div class="card-header">
          <div class="header-left">
            <span class="header-icon">🎯</span>
            <h3>灾备达标率</h3>
          </div>
        </div>

        <div class="compliance-list">
          <div class="compliance-item">
            <div class="compliance-header">
              <span class="compliance-label">RTO 达标率</span>
              <span class="compliance-value">{{ rtoComplianceRate }}%</span>
            </div>
            <div class="progress-bar">
              <div class="progress-fill" :style="{ width: rtoComplianceRate + '%' }"></div>
            </div>
          </div>

          <div class="compliance-item">
            <div class="compliance-header">
              <span class="compliance-label">RPO 达标率</span>
              <span class="compliance-value">{{ rpoComplianceRate }}%</span>
            </div>
            <div class="progress-bar">
              <div class="progress-fill success" :style="{ width: rpoComplianceRate + '%' }"></div>
            </div>
          </div>

          <div class="compliance-item">
            <div class="compliance-header">
              <span class="compliance-label">备份覆盖率</span>
              <span class="compliance-value">{{ backupCoverageRate }}%</span>
            </div>
            <div class="progress-bar">
              <div class="progress-fill info" :style="{ width: backupCoverageRate + '%' }"></div>
            </div>
          </div>

          <div class="compliance-item">
            <div class="compliance-header">
              <span class="compliance-label">异地备份</span>
              <span class="compliance-value">{{ offsiteBackupRatio }}%</span>
            </div>
            <div class="progress-bar">
              <div class="progress-fill warning" :style="{ width: offsiteBackupRatio + '%' }"></div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 最近演练 -->
    <div class="content-card recent-drills">
      <div class="card-header">
        <div class="header-left">
          <span class="header-icon">📋</span>
          <h3>最近演练记录</h3>
        </div>
      </div>

      <div class="drill-list">
        <div v-for="drill in recentDrills" :key="drill.drillId" class="drill-item">
          <div class="drill-info">
            <div class="drill-name">{{ drill.drillName }}</div>
            <div class="drill-meta">
              <span class="drill-id">#{{ drill.drillId }}</span>
              <span class="drill-date">{{ drill.drillDate }}</span>
            </div>
          </div>
          <div class="drill-score" :class="getScoreClass(drill.drillScore)">
            <span class="score-value">{{ drill.drillScore || 'N/A' }}</span>
            <span class="score-label">分</span>
          </div>
        </div>

        <div v-if="recentDrills.length === 0" class="empty-state">
          <span class="empty-icon">📭</span>
          <p>暂无演练记录</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getDashboardData } from '@/api/dashboard'

const summary = ref({})
const clusters = ref([])
const recentDrills = ref([])
const rtoComplianceRate = ref(0)
const rpoComplianceRate = ref(0)
const backupCoverageRate = ref(0)
const offsiteBackupRatio = ref(0)

const loadData = async () => {
  try {
    const res = await getDashboardData()
    summary.value = res.data.summary || {}
    clusters.value = res.data.clusters || []
    recentDrills.value = res.data.recentDrills || []
    rtoComplianceRate.value = res.data.rtoComplianceRate || 0
    rpoComplianceRate.value = res.data.rpoComplianceRate || 0
    backupCoverageRate.value = res.data.backupCoverageRate || 0
    offsiteBackupRatio.value = res.data.offsiteBackupRatio || 0
  } catch (error) {
    console.error('加载数据失败', error)
  }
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
  const map = {
    healthy: '健康',
    warning: '警告',
    critical: '异常',
    unknown: '未知'
  }
  return map[status] || status
}

const getScoreClass = (score) => {
  if (score >= 90) return 'score-excellent'
  if (score >= 75) return 'score-good'
  if (score >= 60) return 'score-average'
  return 'score-poor'
}

onMounted(() => {
  loadData()
  setInterval(loadData, 30000)
})
</script>

<style scoped>
.dashboard-container {
  padding: 0;
  position: relative;
  z-index: 1;
}

/* 统计卡片网格 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 24px;
  position: relative;
  overflow: hidden;
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-glow);
}

.stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
}

.stat-primary::before { background: var(--gradient-primary); }
.stat-success::before { background: linear-gradient(135deg, #00ff88 0%, #00cc66 100%); }
.stat-warning::before { background: var(--gradient-warning); }
.stat-info::before { background: linear-gradient(135deg, #00d4ff 0%, #00aaff 100%); }

.stat-icon {
  font-size: 36px;
  margin-bottom: 16px;
}

.stat-content {
  position: relative;
  z-index: 1;
}

.stat-value {
  font-family: var(--font-tech);
  font-size: 42px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: var(--text-secondary);
  text-transform: uppercase;
  letter-spacing: 1px;
}

.stat-decoration {
  position: absolute;
  bottom: -20px;
  right: -20px;
  width: 100px;
  height: 100px;
  border-radius: 50%;
  opacity: 0.1;
}

.stat-primary .stat-decoration { background: var(--primary-color); }
.stat-success .stat-decoration { background: var(--success-color); }
.stat-warning .stat-decoration { background: var(--warning-color); }
.stat-info .stat-decoration { background: var(--primary-color); }

/* 主要内容区 */
.main-content {
  display: grid;
  grid-template-columns: 1.5fr 1fr;
  gap: 20px;
  margin-bottom: 24px;
}

.content-card {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  overflow: hidden;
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
  0%, 100% {
    opacity: 1;
    transform: scale(1);
  }
  50% {
    opacity: 0.5;
    transform: scale(1.2);
  }
}

/* 集群列表 */
.cluster-list {
  padding: 16px;
}

.cluster-item {
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 12px;
  transition: all 0.3s ease;
}

.cluster-item:last-child {
  margin-bottom: 0;
}

.cluster-item:hover {
  border-color: var(--primary-color);
  box-shadow: var(--shadow-glow);
}

.cluster-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.cluster-name {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
}

.cluster-icon {
  font-size: 18px;
}

.cluster-status-badge {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.status-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
}

.status-healthy {
  background: var(--success-glow);
  color: var(--success-color);
}
.status-healthy .status-dot { background: var(--success-color); }

.status-warning {
  background: var(--warning-glow);
  color: var(--warning-color);
}
.status-warning .status-dot { background: var(--warning-color); }

.status-critical {
  background: var(--danger-glow);
  color: var(--danger-color);
}
.status-critical .status-dot { background: var(--danger-color); }

.status-unknown {
  background: var(--bg-card);
  color: var(--text-muted);
}
.status-unknown .status-dot { background: var(--text-muted); }

.cluster-metrics {
  display: flex;
  gap: 16px;
}

.metric-item {
  flex: 1;
}

.metric-label {
  display: block;
  font-size: 11px;
  color: var(--text-muted);
  text-transform: uppercase;
  letter-spacing: 1px;
  margin-bottom: 4px;
}

.metric-value {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-secondary);
}

.metric-value.success {
  color: var(--success-color);
}

.metric-value.danger {
  color: var(--danger-color);
}

/* 达标率列表 */
.compliance-list {
  padding: 20px 24px;
}

.compliance-item {
  margin-bottom: 24px;
}

.compliance-item:last-child {
  margin-bottom: 0;
}

.compliance-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}

.compliance-label {
  font-size: 13px;
  color: var(--text-secondary);
  font-weight: 500;
}

.compliance-value {
  font-family: var(--font-tech);
  font-size: 18px;
  font-weight: 700;
  color: var(--primary-color);
}

.progress-bar {
  height: 8px;
  background: var(--bg-secondary);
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
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  animation: shimmer 2s infinite;
}

@keyframes shimmer {
  0% {
    transform: translateX(-100%);
  }
  100% {
    transform: translateX(100%);
  }
}

.progress-fill.success { background: linear-gradient(135deg, #00ff88 0%, #00cc66 100%); }
.progress-fill.warning { background: var(--gradient-warning); }
.progress-fill.info { background: linear-gradient(135deg, #00d4ff 0%, #00aaff 100%); }

/* 演练列表 */
.recent-drills {
  margin-top: 0;
}

.drill-list {
  padding: 16px;
}

.drill-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 12px;
  transition: all 0.3s ease;
}

.drill-item:last-child {
  margin-bottom: 0;
}

.drill-item:hover {
  border-color: var(--primary-color);
  transform: translateX(4px);
}

.drill-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 6px;
}

.drill-meta {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: var(--text-muted);
}

.drill-id {
  font-family: var(--font-tech);
  color: var(--primary-color);
}

.drill-score {
  display: flex;
  align-items: baseline;
  gap: 4px;
  padding: 8px 16px;
  border-radius: 8px;
  min-width: 80px;
  justify-content: center;
}

.score-value {
  font-family: var(--font-tech);
  font-size: 24px;
  font-weight: 700;
}

.score-label {
  font-size: 12px;
  opacity: 0.8;
}

.score-excellent {
  background: var(--success-glow);
  color: var(--success-color);
}

.score-good {
  background: var(--primary-glow);
  color: var(--primary-color);
}

.score-average {
  background: var(--warning-glow);
  color: var(--warning-color);
}

.score-poor {
  background: var(--danger-glow);
  color: var(--danger-color);
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 40px;
  color: var(--text-muted);
}

.empty-icon {
  font-size: 48px;
  display: block;
  margin-bottom: 16px;
  opacity: 0.5;
}

.empty-state p {
  font-size: 14px;
}

/* 响应式 */
@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .main-content {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }

  .cluster-metrics {
    flex-direction: column;
    gap: 8px;
  }

  .drill-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .drill-score {
    width: 100%;
  }
}
</style>
