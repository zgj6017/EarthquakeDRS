<template>
  <div class="simulate-container">
    <!-- 页面头部 -->
    <PageHeader icon="⚡" title="故障模拟">
      <template #actions>
      </template>
    </PageHeader>

    <!-- 模拟配置卡片 -->
    <div class="content-card">
      <div class="card-header">
        <div class="header-left">
          <span class="header-icon">🔧</span>
          <h3>模拟配置</h3>
        </div>
      </div>

      <div class="simulate-form">
        <el-form :model="form" :rules="rules" ref="formRef" label-width="140px" class="tech-form">
          <div class="form-grid">
            <el-form-item label="选择集群" prop="configId">
              <el-select v-model="form.configId" placeholder="请选择" class="dark-select">
                <el-option v-for="c in configs" :key="c.configId" :label="c.clusterName" :value="c.configId" />
              </el-select>
            </el-form-item>
            <el-form-item label="故障类型" prop="faultType">
              <el-select v-model="form.faultType" placeholder="请选择" class="dark-select">
                <el-option label="主库断电" value="power_outage" />
                <el-option label="网络分区" value="network_split" />
                <el-option label="磁盘IO高负载" value="disk_io_high" />
                <el-option label="主从同步延迟" value="replication_lag" />
                <el-option label="数据库锁等待" value="lock_wait" />
              </el-select>
            </el-form-item>
            <el-form-item label="持续时间(秒)" prop="durationSec">
              <el-input-number v-model="form.durationSec" :min="10" :max="3600" class="tech-number" />
            </el-form-item>
          </div>
          <div class="form-actions">
            <el-button class="tech-button start-btn" @click="submitForm" :loading="loading">
              <span class="btn-icon">▶</span>
              开始模拟
            </el-button>
            <el-button class="tech-button-secondary" @click="resetForm">
              <span class="btn-icon">🔄</span>
              重置
            </el-button>
          </div>
        </el-form>
      </div>
    </div>

    <!-- 模拟记录卡片 -->
    <div class="content-card">
      <div class="card-header">
        <div class="header-left">
          <span class="header-icon">📋</span>
          <h3>模拟记录</h3>
        </div>
      </div>

      <div class="record-list">
        <div v-for="record in records" :key="record.simulationId" class="record-item">
          <div class="record-header">
            <div class="record-info">
              <div class="record-name">
                <span class="record-icon">⚡</span>
                {{ getFaultTypeText(record.faultType) }}
              </div>
              <div class="record-meta">
                <span class="meta-item">
                  <span class="meta-icon">🏢</span>
                  {{ record.clusterName }}
                </span>
                <span class="meta-item">
                  <span class="meta-icon">🔗</span>
                  ID: {{ record.simulationId }}
                </span>
              </div>
            </div>
            <div class="record-status">
              <span class="status-badge" :class="getStatusClass(record.simulationStatus)">
                <span class="status-dot"></span>
                {{ getStatusText(record.simulationStatus) }}
              </span>
            </div>
          </div>

          <div class="record-details">
            <div class="detail-item">
              <span class="detail-label">持续时间</span>
              <span class="detail-value">{{ record.durationSec }}秒</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">开始时间</span>
              <span class="detail-value">{{ record.startTime || '未开始' }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">结束时间</span>
              <span class="detail-value">{{ record.endTime || '未结束' }}</span>
            </div>
          </div>

          <div class="record-actions" v-if="record.simulationStatus === 'pending' || record.simulationStatus === 'running'">
            <el-button size="small" class="action-btn stop" @click="stopSimulation(record.simulationId)">
              <span class="btn-icon">⏹</span>
              停止模拟
            </el-button>
          </div>
        </div>

        <div v-if="records.length === 0" class="empty-state">
          <span class="empty-icon">⚡</span>
          <p>暂无模拟记录</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getConfigs } from '@/api/config'
import { simulateFault, stopFaultSimulation, getFaultSimulations } from '@/api/simulate'
import PageHeader from '@/components/PageHeader.vue'

const formRef = ref(null)
const loading = ref(false)
const configs = ref([])
const records = ref([])

const form = ref({
  configId: null,
  faultType: '',
  durationSec: 60
})

const rules = {
  configId: [{ required: true, message: '请选择集群', trigger: 'change' }],
  faultType: [{ required: true, message: '请选择故障类型', trigger: 'change' }],
  durationSec: [{ required: true, message: '请输入持续时间', trigger: 'blur' }]
}

const loadConfigs = async () => {
  try {
    const res = await getConfigs()
    configs.value = res.data || []
  } catch (error) {
    ElMessage.error('加载集群配置失败')
  }
}

const loadRecords = async () => {
  try {
    const res = await getFaultSimulations()
    records.value = res.data || []
  } catch (error) {
    ElMessage.error('加载模拟记录失败')
  }
}

const submitForm = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await simulateFault(form.value)
        ElMessage.success('故障模拟已启动')
        resetForm()
        loadRecords()
      } catch (error) {
        ElMessage.error('启动故障模拟失败')
      } finally {
        loading.value = false
      }
    }
  })
}

const resetForm = () => {
  form.value = {
    configId: null,
    faultType: '',
    durationSec: 60
  }
  if (formRef.value) {
    formRef.value.resetFields()
  }
}

const stopSimulation = async (id) => {
  try {
    await ElMessageBox.confirm('确定要停止该故障模拟吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await stopFaultSimulation(id)
    ElMessage.success('已停止故障模拟')
    loadRecords()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('停止故障模拟失败')
    }
  }
}

const getFaultTypeText = (type) => {
  const map = {
    power_outage: '主库断电',
    network_split: '网络分区',
    disk_io_high: '磁盘IO高负载',
    replication_lag: '主从同步延迟',
    lock_wait: '数据库锁等待'
  }
  return map[type] || type
}

const getStatusClass = (status) => {
  const map = {
    pending: 'status-pending',
    running: 'status-running',
    completed: 'status-success',
    failed: 'status-failed'
  }
  return map[status] || 'status-unknown'
}

const getStatusText = (status) => {
  const map = { pending: '待执行', running: '执行中', completed: '已完成', failed: '失败' }
  return map[status] || status
}

onMounted(() => {
  loadConfigs()
  loadRecords()
})
</script>

<style scoped>
.simulate-container {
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

/* 模拟表单 */
.simulate-form {
  padding: 24px;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.tech-form :deep(.el-form-item__label) {
  color: var(--text-secondary);
}

.form-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
}

.start-btn {
  background: var(--gradient-primary);
  border: none;
}

.btn-icon {
  font-size: 14px;
  margin-right: 6px;
}

/* 记录列表 */
.record-list {
  padding: 16px;
}

.record-item {
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 16px;
  transition: all 0.3s ease;
  position: relative;
}

.record-item:last-child {
  margin-bottom: 0;
}

.record-item:hover {
  border-color: var(--primary-color);
  transform: translateY(-2px);
  box-shadow: var(--shadow-glow);
}

/* 记录头部 */
.record-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 16px;
}

.record-name {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.record-icon {
  font-size: 20px;
}

.record-meta {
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
.status-badge {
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
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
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

/* 记录详情 */
.record-details {
  display: flex;
  gap: 24px;
  margin-bottom: 16px;
}

.detail-item {
  flex: 1;
}

.detail-label {
  display: block;
  font-size: 11px;
  color: var(--text-muted);
  text-transform: uppercase;
  letter-spacing: 1px;
  margin-bottom: 6px;
}

.detail-value {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-secondary);
}

/* 操作按钮 */
.record-actions {
  display: flex;
  gap: 12px;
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

.action-btn.stop {
  background: var(--danger-glow);
  color: var(--danger-color);
  border: 1px solid var(--danger-color);
}

.action-btn.stop:hover {
  background: var(--danger-color);
  color: white;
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

/* 响应式 */
@media (max-width: 768px) {
  .form-grid {
    grid-template-columns: 1fr;
  }

  .record-details {
    flex-direction: column;
    gap: 16px;
  }
}

/* 深色科技风 Select 样式 */
.dark-select {
  width: 100%;
}

.dark-select :deep(.el-input__wrapper) {
  background: #0f172a !important;
  border: 1px solid #1890ff !important;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.dark-select :deep(.el-input__wrapper:hover) {
  border-color: #1890ff !important;
  box-shadow: 0 0 12px rgba(24, 144, 255, 0.4) !important;
}

.dark-select :deep(.el-input__wrapper.is-focus) {
  border-color: #1890ff !important;
  box-shadow: 0 0 16px rgba(24, 144, 255, 0.5) !important;
}

.dark-select :deep(.el-input__inner) {
  color: #ffffff !important;
  background: transparent !important;
}

.dark-select :deep(.el-input__inner::placeholder) {
  color: #94a3b8 !important;
}

.dark-select :deep(.el-select__caret) {
  color: #60a5fa !important;
}

.dark-select :deep(.el-select-dropdown) {
  background: #0f172a !important;
  border: 1px solid #1890ff !important;
  border-radius: 8px;
}

.dark-select :deep(.el-select-dropdown__item) {
  color: #ffffff !important;
  background: transparent !important;
}

.dark-select :deep(.el-select-dropdown__item:hover) {
  background: rgba(24, 144, 255, 0.15) !important;
}

.dark-select :deep(.el-select-dropdown__item.selected) {
  background: rgba(24, 144, 255, 0.2) !important;
  color: #60a5fa !important;
}
</style>