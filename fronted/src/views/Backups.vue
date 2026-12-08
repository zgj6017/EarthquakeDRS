<template>
  <div class="backups-container">
    <!-- 页面头部 -->
    <PageHeader icon="💾" title="备份管理">
      <template #actions>
        <el-select v-model="selectedConfigId" placeholder="请选择集群" @change="loadData" class="tech-select" style="width: 200px">
          <el-option v-for="c in configs" :key="c.configId" :label="c.clusterName" :value="c.configId" />
        </el-select>
        <el-button class="tech-button" @click="handleAdd">
          <span class="btn-icon">➕</span>
          新增备份
        </el-button>
      </template>
    </PageHeader>

    <!-- 备份列表 -->
    <div class="content-card">
      <div class="backup-list">
        <div v-for="backup in backups" :key="backup.backupId" class="backup-item">
          <div class="backup-header">
            <div class="backup-info">
              <div class="backup-name">
                <span class="backup-icon">📦</span>
                {{ backup.backupTypeName }}
              </div>
              <div class="backup-meta">
                <span class="meta-item">
                  <span class="meta-icon">🔗</span>
                  ID: {{ backup.backupId }}
                </span>
                <span class="meta-item">
                  <span class="meta-icon">📅</span>
                  {{ backup.backupTime }}
                </span>
              </div>
            </div>
            <div class="backup-size">
              <span class="size-value">{{ backup.backupSizeReadable }}</span>
            </div>
          </div>

          <div class="backup-details">
            <div class="detail-group">
              <div class="detail-item">
                <span class="detail-label">存储路径</span>
                <span class="detail-value">{{ backup.backupPath }}</span>
              </div>
            </div>
            <div class="detail-group">
              <div class="detail-item">
                <span class="detail-label">异地备份</span>
                <span class="detail-value">
                  <span class="status-mini" :class="backup.isOffsite ? 'status-yes' : 'status-no'">
                    {{ backup.isOffsite ? '是' : '否' }}
                  </span>
                  <span v-if="backup.isOffsite" class="location-value">{{ backup.offsiteLocation }}</span>
                </span>
              </div>
              <div class="detail-item">
                <span class="detail-label">保留天数</span>
                <span class="detail-value">{{ backup.retentionDays }}天</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">完整性检查</span>
                <span class="detail-value">
                  <span class="status-mini" :class="backup.integrityCheckPassed ? 'status-pass' : 'status-fail'">
                    <span class="mini-dot"></span>
                    {{ backup.integrityCheckPassed ? '通过' : '未检查' }}
                  </span>
                </span>
              </div>
            </div>
          </div>

          <div class="backup-actions">
            <el-button size="small" class="action-btn check" @click="handleCheck(backup)" :disabled="backup.integrityCheckPassed">
              <span class="btn-icon">🔍</span>
              检查完整性
            </el-button>
          </div>
        </div>

        <div v-if="backups.length === 0" class="empty-state">
          <span class="empty-icon">💾</span>
          <p>暂无备份数据</p>
        </div>
      </div>
    </div>

    <!-- 新增备份对话框 -->
    <el-dialog v-model="dialogVisible" title="新增备份" width="600px" class="tech-dialog">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="140px" class="tech-form">
        <el-form-item label="备份类型" prop="backupType">
          <el-select v-model="form.backupType" placeholder="请选择" style="width: 100%" class="tech-select">
            <el-option label="全量备份" value="full" />
            <el-option label="增量备份" value="incremental" />
            <el-option label="日志备份" value="log" />
          </el-select>
        </el-form-item>
        <el-form-item label="备份路径" prop="backupPath">
          <el-input v-model="form.backupPath" placeholder="请输入备份路径" class="tech-input" />
        </el-form-item>
        <el-form-item label="异地备份" prop="isOffsite">
          <el-switch v-model="form.isOffsite" />
        </el-form-item>
        <el-form-item label="异地位置" prop="offsiteLocation" v-if="form.isOffsite">
          <el-input v-model="form.offsiteLocation" placeholder="请输入异地位置" class="tech-input" />
        </el-form-item>
        <el-form-item label="保留天数" prop="retentionDays">
          <el-input-number v-model="form.retentionDays" :min="1" style="width: 100%" />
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
import { ElMessage } from 'element-plus'
import { getConfigs } from '@/api/config'
import { getBackupsByConfigId, createBackup, checkBackupIntegrity } from '@/api/backup'
import PageHeader from '@/components/PageHeader.vue'

const configs = ref([])
const backups = ref([])
const selectedConfigId = ref(null)
const dialogVisible = ref(false)
const formRef = ref(null)
const form = ref({
  configId: null,
  backupType: 'full',
  backupPath: '',
  isOffsite: false,
  offsiteLocation: '',
  retentionDays: 30
})

const rules = {
  backupType: [{ required: true, message: '请选择备份类型', trigger: 'change' }],
  backupPath: [{ required: true, message: '请输入备份路径', trigger: 'blur' }]
}

const loadData = async () => {
  try {
    const configRes = await getConfigs()
    configs.value = configRes.data || []
    
    if (configs.value.length > 0 && !selectedConfigId.value) {
      selectedConfigId.value = configs.value[0].configId
    }
    
    if (selectedConfigId.value) {
      const backupRes = await getBackupsByConfigId(selectedConfigId.value)
      backups.value = backupRes.data || []
    }
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const handleAdd = () => {
  form.value = {
    configId: selectedConfigId.value,
    backupType: 'full',
    backupPath: '',
    isOffsite: false,
    offsiteLocation: '',
    retentionDays: 30
  }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    await createBackup(form.value)
    ElMessage.success('创建成功')
    dialogVisible.value = false
    loadData()
  } catch (error) {
    if (error !== false) {
      ElMessage.error('操作失败')
    }
  }
}

const handleCheck = async (row) => {
  try {
    const res = await checkBackupIntegrity(row.backupId)
    if (res.data.integrityCheckPassed) {
      ElMessage.success('完整性检查通过')
    } else {
      ElMessage.error('完整性检查失败: ' + res.data.checkResult)
    }
    loadData()
  } catch (error) {
    ElMessage.error('检查失败')
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.backups-container {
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

/* 备份列表 */
.backup-list {
  padding: 16px;
}

.backup-item {
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 16px;
  transition: all 0.3s ease;
  position: relative;
}

.backup-item:last-child {
  margin-bottom: 0;
}

.backup-item:hover {
  border-color: var(--primary-color);
  transform: translateY(-2px);
  box-shadow: var(--shadow-glow);
}

/* 备份头部 */
.backup-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 16px;
}

.backup-name {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.backup-icon {
  font-size: 20px;
}

.backup-meta {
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

/* 备份大小 */
.backup-size {
  display: flex;
  align-items: center;
  padding: 12px 24px;
  border-radius: 12px;
  background: var(--primary-glow);
  border: 1px solid var(--primary-color);
}

.size-value {
  font-family: var(--font-tech);
  font-size: 18px;
  font-weight: 700;
  color: var(--primary-color);
}

/* 备份详情 */
.backup-details {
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
  display: flex;
  align-items: center;
  gap: 8px;
}

/* 小状态标签 */
.status-mini {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 4px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 600;
}

.mini-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.status-yes {
  background: var(--success-glow);
  color: var(--success-color);
  border: 1px solid var(--success-color);
}

.status-no {
  background: var(--bg-card);
  color: var(--text-muted);
  border: 1px solid var(--border-color);
}

.status-pass {
  background: var(--success-glow);
  color: var(--success-color);
  border: 1px solid var(--success-color);
}
.status-pass .mini-dot { background: var(--success-color); }

.status-fail {
  background: var(--warning-glow);
  color: var(--warning-color);
  border: 1px solid var(--warning-color);
}
.status-fail .mini-dot { background: var(--warning-color); }

.location-value {
  color: var(--primary-color);
  font-size: 12px;
}

/* 操作按钮 */
.backup-actions {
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

.action-btn.check {
  background: var(--primary-glow);
  color: var(--primary-color);
  border: 1px solid var(--primary-color);
}

.action-btn.check:hover:not(:disabled) {
  background: var(--primary-color);
  color: var(--bg-primary);
}

.action-btn.check:disabled {
  opacity: 0.5;
  cursor: not-allowed;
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

/* 响应式 */
@media (max-width: 768px) {
  .backup-details {
    flex-direction: column;
    gap: 16px;
  }

  .detail-group {
    width: 100%;
  }

  .backup-size {
    margin-top: 12px;
  }
}
</style>