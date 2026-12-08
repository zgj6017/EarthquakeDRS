<template>
  <div class="drills-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <span class="header-icon">📋</span>
        <h2>{{ isAdmin ? '演练管理' : '我的任务' }}</h2>
      </div>
      <div class="header-right">
        <el-button class="tech-button" @click="handleAdd" v-if="isAdmin">
          <span>开始演练</span>
        </el-button>
      </div>
    </div>

    <!-- 演练列表 -->
    <div class="content-card">
      <div class="drill-list">
        <div v-for="drill in filteredDrills" :key="drill.drillId" class="drill-item" @click="goToDetail(drill)">
          <div class="drill-header">
            <div class="drill-info">
              <div class="drill-name">{{ drill.drillName }}</div>
              <div class="drill-meta">
                <span class="meta-item">
                  <span class="meta-icon">🏢</span>
                  {{ drill.configName }}
                </span>
                <span class="meta-item">
                  <span class="meta-icon">🌋</span>
                  {{ drill.scenarioName }}
                </span>
                <span class="meta-item" v-if="drill.assignee">
                  <span class="meta-icon">👤</span>
                  {{ drill.assignee }}
                </span>
              </div>
            </div>
            <div class="drill-status-badge" :class="getStatusClass(drill.drillStatus)">
              <span class="status-dot"></span>
              {{ getStatusText(drill.drillStatus) }}
            </div>
          </div>

          <div class="drill-metrics">
            <div class="metric-group">
              <div class="metric-item">
                <span class="metric-label">演练ID</span>
                <span class="metric-value">#{{ drill.drillId }}</span>
              </div>
              <div class="metric-item">
                <span class="metric-label">开始时间</span>
                <span class="metric-value">{{ drill.drillStartTime || '未开始' }}</span>
              </div>
              <div class="metric-item">
                <span class="metric-label">结束时间</span>
                <span class="metric-value">{{ drill.drillEndTime || '未结束' }}</span>
              </div>
            </div>

            <div class="metric-group">
              <div class="metric-item">
                <span class="metric-label">RTO</span>
                <span class="metric-value">
                  <span class="value-actual">{{ drill.rtoActualSec || 0 }}</span>
                  <span class="value-separator">/</span>
                  <span class="value-target">{{ drill.rtoTargetSec }}秒</span>
                </span>
              </div>
              <div class="metric-item">
                <span class="metric-label">RPO</span>
                <span class="metric-value">
                  <span class="value-actual">{{ drill.rpoActualSec || 0 }}</span>
                  <span class="value-separator">/</span>
                  <span class="value-target">{{ drill.rpoTargetSec }}秒</span>
                </span>
              </div>
            </div>

            <div class="drill-score" :class="getScoreClass(drill.drillScore)">
              <span class="score-value">{{ drill.drillScore || 'N/A' }}</span>
              <span class="score-label">分</span>
            </div>
          </div>

          <div class="drill-actions" v-if="canStart(drill) || canOperate(drill)">
            <el-button size="small" class="action-btn start" @click.stop="handleStart(drill)" v-if="canStart(drill)">
              <span class="btn-icon">▶</span>
              开始演练
            </el-button>
            <el-button size="small" class="action-btn failover" @click.stop="handleFailover(drill)" v-if="canOperate(drill)">
              <span class="btn-icon">🔄</span>
              执行切换
            </el-button>
            <el-button size="small" class="action-btn complete" @click.stop="handleComplete(drill)" v-if="canOperate(drill)">
              <span class="btn-icon">✓</span>
              结束演练
            </el-button>
          </div>
        </div>

        <div v-if="filteredDrills.length === 0" class="empty-state">
          <span class="empty-icon">📭</span>
          <p>暂无演练数据</p>
        </div>
      </div>
    </div>

    <!-- 开始演练对话框 -->
    <el-dialog v-model="dialogVisible" title="开始演练" width="600px" class="tech-dialog">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="140px" class="tech-form">
        <el-form-item label="演练名称" prop="drillName">
          <el-input v-model="form.drillName" placeholder="请输入演练名称" class="tech-input" />
        </el-form-item>
        <el-form-item label="选择场景" prop="scenarioId">
          <el-select v-model="form.scenarioId" placeholder="请选择" style="width: 100%" class="tech-select">
            <el-option v-for="s in scenarios" :key="s.scenarioId" :label="s.scenarioName" :value="s.scenarioId" />
          </el-select>
        </el-form-item>
        <el-form-item label="选择集群" prop="configId">
          <el-select v-model="form.configId" placeholder="请选择" style="width: 100%" class="tech-select">
            <el-option v-for="c in configs" :key="c.configId" :label="c.clusterName" :value="c.configId" />
          </el-select>
        </el-form-item>
        <el-form-item label="RTO目标(秒)" prop="rtoTargetSec">
          <el-input-number v-model="form.rtoTargetSec" :min="1" style="width: 100%" class="tech-number" />
        </el-form-item>
        <el-form-item label="RPO目标(秒)" prop="rpoTargetSec">
          <el-input-number v-model="form.rpoTargetSec" :min="1" style="width: 100%" class="tech-number" />
        </el-form-item>
        <el-form-item label="自动切换" prop="isAutoFailover">
          <el-switch v-model="form.isAutoFailover" class="tech-switch" />
        </el-form-item>
        <el-form-item label="负责人" prop="assignee">
          <el-select v-model="form.assignee" placeholder="请选择负责人" style="width: 100%" :disabled="responders.length === 0" class="tech-select">
            <el-option
              v-for="r in responders"
              :key="r.userId"
              :label="r.realName ? `${r.realName} (${r.username})` : r.username"
              :value="r.username"
            />
            <el-option v-if="responders.length === 0" value="" disabled label="暂无应急响应人员" />
          </el-select>
          <div v-if="responders.length === 0" class="warning-text">
            ⚠️ 请先注册应急响应人员账号，否则无法开始演练
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false" class="tech-button-secondary">取消</el-button>
        <el-button type="primary" @click="handleSubmit" class="tech-button">开始</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getDrills, startDrill, executeFailover, completeDrill, executeDrill } from '@/api/drill'
import { getScenarios } from '@/api/scenario'
import { getConfigs } from '@/api/config'
import { getUsersByRole } from '@/api/user'


const router = useRouter()
const drills = ref([])
const scenarios = ref([])
const configs = ref([])
const responders = ref([])
const dialogVisible = ref(false)
const formRef = ref(null)
const user = ref(JSON.parse(localStorage.getItem('user') || '{}'))

const form = ref({
  drillName: '',
  scenarioId: null,
  configId: null,
  rtoTargetSec: 20,
  rpoTargetSec: 20,
  isAutoFailover: false,
  assignee: ''
})

const rules = {
  drillName: [{ required: true, message: '请输入演练名称', trigger: 'blur' }],
  scenarioId: [{ required: true, message: '请选择场景', trigger: 'change' }],
  configId: [{ required: true, message: '请选择集群', trigger: 'change' }],
  assignee: [{ required: true, message: '请选择负责人', trigger: 'change' }]
}

const isAdmin = computed(() => user.value?.role === 'admin')

const filteredDrills = computed(() => {
  if (isAdmin.value) {
    return drills.value || []
  }
  // 应急响应人员只能看到自己的任务
  const userName = user.value?.username || user.value?.realName
  return (drills.value || []).filter(drill => {
    return drill.assignee === userName || drill.assignee === user.value?.username
  })
})

const canStart = (row) => {
  // 只有待开始的演练才能开始
  if (row.drillStatus !== 'pending') return false
  
  // 管理员不能开始演练
  if (isAdmin.value) return false
  
  // 应急响应人员只能开始分配给自己的任务
  if (!row.assignee) return false
  const userName = user.value?.username || user.value?.realName
  return row.assignee === userName || row.assignee === user.value?.username
}

const canOperate = (row) => {
  // 只有进行中的演练才能操作
  if (row.drillStatus !== 'running') return false
  
  // 管理员不能操作演练（不能结束演练）
  if (isAdmin.value) return false
  
  // 应急响应人员只能操作分配给自己的任务
  if (!row.assignee) return false
  const userName = user.value?.username || user.value?.realName
  return row.assignee === userName || row.assignee === user.value?.username
}

const loadData = async () => {
  try {
    console.log('开始加载数据...')
    const [drillRes, scenarioRes, configRes, responderRes] = await Promise.all([
      getDrills(),
      getScenarios(),
      getConfigs(),
      getUsersByRole('responder')
    ])
    console.log('演练数据:', drillRes.data)
    console.log('应急响应人员:', responderRes.data)
    drills.value = drillRes.data || []
    scenarios.value = scenarioRes.data || []
    configs.value = configRes.data || []
    responders.value = responderRes.data || []
    console.log('数据加载完成')
  } catch (error) {
    console.error('加载数据失败:', error)
    ElMessage.error('加载数据失败: ' + (error.message || '未知错误'))
  }
}

const handleAdd = () => {
  form.value = {
    drillName: '',
    scenarioId: null,
    configId: null,
    rtoTargetSec: 20,
    rpoTargetSec: 20,
    isAutoFailover: false,
    assignee: ''
  }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    await startDrill(form.value)
    ElMessage.success('演练任务已发布')
    dialogVisible.value = false
    loadData()
  } catch (error) {
    if (error !== false) {
      ElMessage.error('操作失败')
    }
  }
}

const handleStart = async (row) => {
  try {
    await executeDrill(row.drillId)
    ElMessage.success('演练已开始，计时开始')
    loadData()
  } catch (error) {
    ElMessage.error('开始演练失败')
  }
}

const handleFailover = async (row) => {
  try {
    await executeFailover(row.drillId)
    ElMessage.success('切换执行成功')
    loadData()
  } catch (error) {
    ElMessage.error('切换失败')
  }
}

const handleComplete = async (row) => {
  try {
    await completeDrill(row.drillId)
    ElMessage.success('演练已结束')
    loadData()
  } catch (error) {
    ElMessage.error('结束演练失败')
  }
}

const goToDetail = (row) => {
  router.push(`/drills/${row.drillId}`)
}

const getStatusClass = (status) => {
  const map = {
    pending: 'status-pending',
    running: 'status-running',
    success: 'status-success',
    failed: 'status-failed'
  }
  return map[status] || 'status-unknown'
}

const getStatusText = (status) => {
  const map = {
    pending: '待开始',
    running: '进行中',
    success: '已完成',
    failed: '失败',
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
})
</script>

<style scoped>
.drills-container {
  padding: 0;
  position: relative;
  z-index: 1;
}

/* 页面头部 */
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  margin-bottom: 24px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-icon {
  font-size: 24px;
}

.page-header h2 {
  font-family: var(--font-tech);
  font-size: 20px;
  font-weight: 700;
  color: var(--text-primary);
  margin: 0;
  letter-spacing: 2px;
}

.header-right {
  display: flex;
  gap: 12px;
}

/* 内容卡片 */
.content-card {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  overflow: hidden;
}

/* 演练列表 */
.drill-list {
  padding: 16px;
}

.drill-item {
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 16px;
  transition: all 0.3s ease;
  cursor: pointer;
  position: relative;
}

.drill-item:last-child {
  margin-bottom: 0;
}

.drill-item:hover {
  border-color: var(--primary-color);
  transform: translateY(-2px);
  box-shadow: var(--shadow-glow);
}

/* 演练头部 */
.drill-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 16px;
}

.drill-name {
  font-size: 18px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.drill-meta {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: var(--text-secondary);
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.meta-icon {
  font-size: 14px;
}

/* 状态徽章 */
.drill-status-badge {
  display: flex;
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
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.5;
  }
}

.status-pending {
  background: var(--bg-card);
  color: var(--text-muted);
  border: 1px solid var(--border-color);
}
.status-pending .status-dot { background: var(--text-muted); }

.status-running {
  background: var(--primary-glow);
  color: var(--primary-color);
  border: 1px solid var(--primary-color);
}
.status-running .status-dot { 
  background: var(--primary-color);
  animation: status-blink 1s ease-in-out infinite;
}

@keyframes status-blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.3; }
}

.status-success {
  background: var(--success-glow);
  color: var(--success-color);
  border: 1px solid var(--success-color);
}
.status-success .status-dot { background: var(--success-color); }

.status-failed {
  background: var(--danger-glow);
  color: var(--danger-color);
  border: 1px solid var(--danger-color);
}
.status-failed .status-dot { background: var(--danger-color); }

/* 演练指标 */
.drill-metrics {
  display: flex;
  align-items: center;
  gap: 24px;
}

.metric-group {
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
  margin-bottom: 6px;
}

.metric-value {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-secondary);
}

.value-actual {
  color: var(--primary-color);
}

.value-separator {
  color: var(--text-muted);
  margin: 0 4px;
}

.value-target {
  color: var(--text-secondary);
}

/* 评分 */
.drill-score {
  display: flex;
  align-items: baseline;
  gap: 4px;
  padding: 12px 24px;
  border-radius: 12px;
  min-width: 100px;
  justify-content: center;
}

.score-value {
  font-family: var(--font-tech);
  font-size: 28px;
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

/* 操作按钮 */
.drill-actions {
  display: flex;
  gap: 12px;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid var(--border-color);
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 600;
  transition: all 0.3s ease;
}

.btn-icon {
  font-size: 14px;
}

.action-btn.start {
  background: var(--gradient-primary);
  color: var(--bg-primary);
  border: none;
}

.action-btn.start:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 20px var(--primary-glow);
}

.action-btn.failover {
  background: var(--warning-glow);
  color: var(--warning-color);
  border: 1px solid var(--warning-color);
}

.action-btn.failover:hover {
  background: var(--warning-color);
  color: white;
}

.action-btn.complete {
  background: var(--success-glow);
  color: var(--success-color);
  border: 1px solid var(--success-color);
}

.action-btn.complete:hover {
  background: var(--success-color);
  color: var(--bg-primary);
}

/* 空状态 */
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

/* 对话框样式 */
.tech-dialog :deep(.el-dialog) {
  background: var(--bg-card);
  border-radius: 16px;
}

.tech-dialog :deep(.el-dialog__header) {
  background: transparent;
  padding: 20px 24px;
}

.tech-dialog :deep(.el-dialog__title) {
  color: var(--text-primary);
  font-family: var(--font-tech);
  font-weight: 600;
}

.tech-dialog :deep(.el-dialog__body) {
  padding: 24px;
}

.tech-dialog :deep(.el-dialog__footer) {
  background: var(--bg-secondary);
  border-top: 1px solid var(--border-color);
  padding: 16px 24px;
}

.tech-form :deep(.el-form-item__label) {
  color: var(--text-secondary);
}

.warning-text {
  color: var(--warning-color);
  font-size: 12px;
  margin-top: 8px;
}

/* 响应式 */
@media (max-width: 768px) {
  .drill-metrics {
    flex-direction: column;
    gap: 16px;
  }

  .metric-group {
    width: 100%;
  }

  .drill-score {
    width: 100%;
    justify-content: flex-start;
  }

  .drill-actions {
    flex-wrap: wrap;
  }
}
</style>