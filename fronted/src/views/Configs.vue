<template>
  <div class="configs-container">
    <!-- 页面头部 -->
    <PageHeader icon="⚙️" title="灾备配置管理">
      <template #actions>
        <el-button class="tech-button" @click="handleAdd">
          <span>新增配置</span>
        </el-button>
      </template>
    </PageHeader>

    <!-- 配置列表 -->
    <div class="content-card">
      <div class="config-list">
        <div 
          v-for="config in configs" 
          :key="config.configId" 
          class="config-item"
          @click="handleEdit(config)"
        >
          <div class="click-indicator">
            <span class="click-icon">👆</span>
            <span class="click-text">点击查看/编辑</span>
          </div>

          <div class="config-header">
            <div class="config-info">
              <div class="config-name">
                <span class="config-icon">🏢</span>
                {{ config.clusterName }}
              </div>
              <div class="config-meta">
                <span class="meta-item">
                  <span class="meta-icon">🔗</span>
                  ID: {{ config.configId }}
                </span>
              </div>
            </div>
            <div class="config-status">
              <div class="status-badge" :class="config.autoFailoverEnabled ? 'status-enabled' : 'status-disabled'">
                <span class="status-dot"></span>
                {{ config.autoFailoverEnabled ? '自动切换' : '手动切换' }}
              </div>
              <div class="mode-badge" :class="config.replicationMode === 'sync' ? 'mode-sync' : 'mode-async'">
                {{ config.replicationMode === 'sync' ? '同步模式' : '异步模式' }}
              </div>
            </div>
          </div>

          <div class="config-details">
            <div class="detail-group">
              <div class="detail-item">
                <span class="detail-label">主库地址</span>
                <span class="detail-value">{{ config.primaryHost }}:{{ config.primaryPort }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">备库地址</span>
                <span class="detail-value">{{ config.standbyHost }}:{{ config.standbyPort }}</span>
              </div>
            </div>
            <div class="detail-group">
              <div class="detail-item">
                <span class="detail-label">心跳间隔</span>
                <span class="detail-value">{{ config.heartbeatIntervalSec }}秒</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">故障阈值</span>
                <span class="detail-value">{{ config.failoverThresholdSec }}秒</span>
              </div>
            </div>
          </div>

          <div class="config-actions">
            <el-button size="small" class="action-btn edit" @click.stop="handleEdit(config)">
              <span class="btn-icon">✏️</span>
              编辑
            </el-button>
            <el-button size="small" class="action-btn delete" @click.stop="handleDelete(config)">
              <span class="btn-icon">🗑️</span>
              删除
            </el-button>
          </div>
        </div>

        <div v-if="configs.length === 0" class="empty-state">
          <span class="empty-icon">📭</span>
          <p>暂无配置数据</p>
        </div>
      </div>
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑配置' : '新增配置'" width="600px" class="tech-dialog">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="140px" class="tech-form">
        <el-form-item label="集群名称" prop="clusterName">
          <el-input v-model="form.clusterName" placeholder="请输入集群名称" class="tech-input" />
        </el-form-item>
        <el-form-item label="主库地址" prop="primaryHost">
          <el-input v-model="form.primaryHost" placeholder="请输入主库地址" class="tech-input" />
        </el-form-item>
        <el-form-item label="主库端口" prop="primaryPort">
          <div class="input-number-container">
            <div class="number-btn" @click="adjustPrimaryPort(-1)">
              <span>−</span>
            </div>
            <span class="port-display">{{ form.primaryPort }}</span>
            <div class="number-btn" @click="adjustPrimaryPort(1)">
              <span>+</span>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="备库地址" prop="standbyHost">
          <el-input v-model="form.standbyHost" placeholder="请输入备库地址" class="tech-input" />
        </el-form-item>
        <el-form-item label="备库端口" prop="standbyPort">
          <div class="input-number-container">
            <div class="number-btn" @click="adjustStandbyPort(-1)">
              <span>−</span>
            </div>
            <span class="port-display">{{ form.standbyPort }}</span>
            <div class="number-btn" @click="adjustStandbyPort(1)">
              <span>+</span>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="同步模式" prop="replicationMode">
          <el-select v-model="form.replicationMode" placeholder="请选择" style="width: 100%" class="tech-select">
            <el-option label="同步" value="sync" />
            <el-option label="异步" value="async" />
          </el-select>
        </el-form-item>
        <el-form-item label="自动切换" prop="autoFailoverEnabled">
          <el-switch v-model="form.autoFailoverEnabled" />
        </el-form-item>
        <el-form-item label="心跳间隔(秒)" prop="heartbeatIntervalSec">
          <div class="input-number-container">
            <div class="number-btn" @click="adjustHeartbeat(-1)">
              <span>−</span>
            </div>
            <span class="heartbeat-display">{{ form.heartbeatIntervalSec }}</span>
            <div class="number-btn" @click="adjustHeartbeat(1)">
              <span>+</span>
            </div>
            <span class="heartbeat-unit">秒</span>
          </div>
        </el-form-item>
        <el-form-item label="故障阈值(秒)" prop="failoverThresholdSec">
          <div class="input-number-container">
            <div class="number-btn" @click="adjustThreshold(-1)">
              <span>−</span>
            </div>
            <span class="threshold-display">{{ form.failoverThresholdSec }}</span>
            <div class="number-btn" @click="adjustThreshold(1)">
              <span>+</span>
            </div>
            <span class="threshold-unit">秒</span>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false" class="tech-button-secondary">取消</el-button>
        <el-button type="primary" @click="handleSubmit" class="tech-button">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getConfigs, createConfig, updateConfig, deleteConfig } from '@/api/config'
import PageHeader from '@/components/PageHeader.vue'

const configs = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const form = ref({
  configId: null,
  clusterName: '',
  primaryHost: '',
  primaryPort: 3306,
  standbyHost: '',
  standbyPort: 3306,
  replicationMode: 'async',
  autoFailoverEnabled: false,
  heartbeatIntervalSec: 5,
  failoverThresholdSec: 30
})

const rules = {
  clusterName: [{ required: true, message: '请输入集群名称', trigger: 'blur' }],
  primaryHost: [{ required: true, message: '请输入主库地址', trigger: 'blur' }],
  standbyHost: [{ required: true, message: '请输入备库地址', trigger: 'blur' }]
}

const loadData = async () => {
  try {
    const res = await getConfigs()
    configs.value = res.data || []
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const handleAdd = () => {
  isEdit.value = false
  form.value = {
    configId: null,
    clusterName: '',
    primaryHost: '',
    primaryPort: 3306,
    standbyHost: '',
    standbyPort: 3306,
    replicationMode: 'async',
    autoFailoverEnabled: false,
    heartbeatIntervalSec: 5,
    failoverThresholdSec: 30
  }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该配置吗?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteConfig(row.configId)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    if (isEdit.value) {
      await updateConfig(form.value.configId, form.value)
      ElMessage.success('更新成功')
    } else {
      await createConfig(form.value)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    if (error !== false) {
      ElMessage.error('操作失败')
    }
  }
}

const adjustPrimaryPort = (delta) => {
  const newValue = form.value.primaryPort + delta
  if (newValue >= 1 && newValue <= 65535) {
    form.value.primaryPort = newValue
  }
}

const adjustStandbyPort = (delta) => {
  const newValue = form.value.standbyPort + delta
  if (newValue >= 1 && newValue <= 65535) {
    form.value.standbyPort = newValue
  }
}

const adjustHeartbeat = (delta) => {
  const newValue = form.value.heartbeatIntervalSec + delta
  if (newValue >= 1) {
    form.value.heartbeatIntervalSec = newValue
  }
}

const adjustThreshold = (delta) => {
  const newValue = form.value.failoverThresholdSec + delta
  if (newValue >= 1) {
    form.value.failoverThresholdSec = newValue
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.configs-container {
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
}

/* 配置列表 */
.config-list {
  padding: 16px;
}

.config-item {
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 16px;
  transition: all 0.3s ease;
  position: relative;
  cursor: pointer;
}

.config-item:last-child {
  margin-bottom: 0;
}

.config-item:hover {
  border-color: var(--primary-color);
  transform: translateY(-2px);
  box-shadow: var(--shadow-glow);
}

/* 点击指示器 */
.click-indicator {
  position: absolute;
  top: 12px;
  right: 12px;
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 6px 12px;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 20px;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.config-item:hover .click-indicator {
  opacity: 1;
}

.click-icon {
  font-size: 12px;
}

.click-text {
  font-size: 11px;
  color: var(--text-muted);
}

/* 配置头部 */
.config-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 16px;
}

.config-name {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.config-icon {
  font-size: 20px;
}

.config-meta {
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
.config-status {
  display: flex;
  gap: 8px;
}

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

.status-enabled {
  background: var(--success-glow);
  color: var(--success-color);
  border: 1px solid var(--success-color);
}
.status-enabled .status-dot { background: var(--success-color); }

.status-disabled {
  background: var(--bg-card);
  color: var(--text-muted);
  border: 1px solid var(--border-color);
}
.status-disabled .status-dot { background: var(--text-muted); }

.mode-badge {
  padding: 6px 16px;
  border-radius: 12px;
  font-size: 13px;
  font-weight: 600;
}

.mode-sync {
  background: var(--primary-glow);
  color: var(--primary-color);
  border: 1px solid var(--primary-color);
}

.mode-async {
  background: var(--warning-glow);
  color: var(--warning-color);
  border: 1px solid var(--warning-color);
}

/* 配置详情 */
.config-details {
  display: flex;
  gap: 24px;
  margin-bottom: 16px;
}

.detail-group {
  display: flex;
  gap: 16px;
  flex: 1;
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
.config-actions {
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

.btn-icon {
  font-size: 14px;
}

.action-btn.edit {
  background: var(--primary-glow);
  color: var(--primary-color);
  border: 1px solid var(--primary-color);
}

.action-btn.edit:hover {
  background: var(--primary-color);
  color: var(--bg-primary);
}

.action-btn.delete {
  background: var(--danger-glow);
  color: var(--danger-color);
  border: 1px solid var(--danger-color);
}

.action-btn.delete:hover {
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

/* 自定义数字输入器 */
.input-number-container {
  display: flex;
  align-items: center;
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: 8px;
  overflow: hidden;
  height: 40px;
}

.number-btn {
  width: 36px;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  border: none;
  cursor: pointer;
  transition: all 0.3s ease;
}

.number-btn span {
  font-size: 18px;
  font-weight: 300;
  color: var(--text-secondary);
}

.number-btn:hover {
  background: var(--primary-glow);
}

.number-btn:hover span {
  color: var(--primary-color);
}

.number-btn:active {
  background: var(--primary-color);
}

.number-btn:active span {
  color: var(--bg-primary);
}

/* 显示数值 */
.port-display,
.heartbeat-display,
.threshold-display {
  font-family: var(--font-tech);
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
  padding: 0 16px;
  min-width: 60px;
  text-align: center;
}

.heartbeat-unit,
.threshold-unit {
  font-size: 12px;
  color: var(--text-muted);
  padding-right: 16px;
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

/* 响应式 */
@media (max-width: 768px) {
  .config-details {
    flex-direction: column;
    gap: 16px;
  }

  .detail-group {
    width: 100%;
  }

  .config-status {
    flex-direction: column;
    gap: 8px;
  }

  .input-number-container {
    padding: 8px 12px;
  }

  .number-btn {
    width: 32px;
    height: 32px;
  }
}
</style>