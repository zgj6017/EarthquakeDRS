<template>
  <div class="scenarios-container">
    <!-- 页面头部 -->
    <PageHeader icon="🌋" title="灾情场景管理">
      <template #actions>
        <el-button class="tech-button" @click="handleAdd">
          <span>新增场景</span>
        </el-button>
      </template>
    </PageHeader>

    <!-- 场景列表 -->
    <div class="content-card">
      <div class="scenario-list">
        <div 
          v-for="scenario in scenarios" 
          :key="scenario.scenarioId" 
          class="scenario-item"
          @click="handleEdit(scenario)"
        >
          <div class="click-indicator">
            <span class="click-icon">👆</span>
            <span class="click-text">点击查看/编辑</span>
          </div>

          <div class="scenario-header">
            <div class="scenario-info">
              <div class="scenario-name">
                <span class="scenario-icon">🌋</span>
                {{ scenario.scenarioName }}
              </div>
              <div class="scenario-meta">
                <span class="meta-item">
                  <span class="meta-icon">🔗</span>
                  ID: {{ scenario.scenarioId }}
                </span>
                <span class="meta-item">
                  <span class="meta-icon">👤</span>
                  {{ scenario.createdBy }}
                </span>
                <span class="meta-item">
                  <span class="meta-icon">📅</span>
                  {{ scenario.createdAt }}
                </span>
              </div>
            </div>
            <div class="scenario-magnitude">
              <span class="magnitude-value">{{ scenario.earthquakeMagnitude }}</span>
              <span class="magnitude-label">级地震</span>
            </div>
          </div>

          <div class="scenario-details">
            <div class="detail-group">
              <div class="detail-item">
                <span class="detail-label">震中距离</span>
                <span class="detail-value">{{ scenario.epicenterDistanceKm }} km</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">余震次数</span>
                <span class="detail-value">{{ scenario.aftershockCount }} 次</span>
              </div>
            </div>
            <div class="detail-group">
              <div class="detail-item">
                <span class="detail-label">暴雨叠加</span>
                <span class="detail-value">
                  <span class="status-mini" :class="scenario.hasRainfall ? 'status-yes' : 'status-no'">
                    {{ scenario.hasRainfall ? '是' : '否' }}
                  </span>
                  <span v-if="scenario.hasRainfall" class="rainfall-value">{{ scenario.rainfallMm }}mm</span>
                </span>
              </div>
              <div class="detail-item">
                <span class="detail-label">模拟断电</span>
                <span class="detail-value">
                  <span class="status-mini" :class="scenario.powerOutageSimulated ? 'status-danger' : 'status-no'">
                    {{ scenario.powerOutageSimulated ? '是' : '否' }}
                  </span>
                </span>
              </div>
            </div>
          </div>

          <div class="scenario-actions">
            <el-button size="small" class="action-btn edit" @click.stop="handleEdit(scenario)">
              <span class="btn-icon">✏️</span>
              编辑
            </el-button>
            <el-button size="small" class="action-btn delete" @click.stop="handleDelete(scenario)">
              <span class="btn-icon">🗑️</span>
              删除
            </el-button>
          </div>
        </div>

        <div v-if="scenarios.length === 0" class="empty-state">
          <span class="empty-icon">📭</span>
          <p>暂无场景数据</p>
        </div>
      </div>
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑场景' : '新增场景'" width="600px" class="tech-dialog">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="140px" class="tech-form">
        <el-form-item label="场景名称" prop="scenarioName">
          <el-input v-model="form.scenarioName" placeholder="请输入场景名称" class="tech-input" />
        </el-form-item>
        <el-form-item label="震级" prop="earthquakeMagnitude">
          <div class="input-number-container">
            <div class="number-btn" @click="adjustMagnitude(-0.1)">
              <span>−</span>
            </div>
            <span class="magnitude-display">{{ form.earthquakeMagnitude }}</span>
            <div class="number-btn" @click="adjustMagnitude(0.1)">
              <span>+</span>
            </div>
            <span class="magnitude-unit">级</span>
          </div>
        </el-form-item>
        <el-form-item label="距数据中心(km)" prop="epicenterDistanceKm">
          <div class="input-number-container">
            <div class="number-btn" @click="adjustDistance(-1)">
              <span>−</span>
            </div>
            <span class="distance-display">{{ form.epicenterDistanceKm }}</span>
            <div class="number-btn" @click="adjustDistance(1)">
              <span>+</span>
            </div>
            <span class="distance-unit">km</span>
          </div>
        </el-form-item>
        <el-form-item label="余震次数" prop="aftershockCount">
          <div class="input-number-container">
            <div class="number-btn" @click="adjustAftershock(-1)">
              <span>−</span>
            </div>
            <span class="aftershock-display">{{ form.aftershockCount }}</span>
            <div class="number-btn" @click="adjustAftershock(1)">
              <span>+</span>
            </div>
            <span class="aftershock-unit">次</span>
          </div>
        </el-form-item>
        <el-form-item label="叠加暴雨" prop="hasRainfall">
          <el-switch v-model="form.hasRainfall" />
        </el-form-item>
        <el-form-item label="降雨量(mm)" prop="rainfallMm" v-if="form.hasRainfall">
          <div class="input-number-container">
            <div class="number-btn" @click="adjustRainfall(-1)">
              <span>−</span>
            </div>
            <span class="rainfall-display">{{ form.rainfallMm || 0 }}</span>
            <div class="number-btn" @click="adjustRainfall(1)">
              <span>+</span>
            </div>
            <span class="rainfall-unit">mm</span>
          </div>
        </el-form-item>
        <el-form-item label="模拟断电" prop="powerOutageSimulated">
          <el-switch v-model="form.powerOutageSimulated" />
        </el-form-item>
        <el-form-item label="创建人" prop="createdBy">
          <el-input v-model="form.createdBy" placeholder="请输入创建人" class="tech-input" />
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
import { getScenarios, createScenario, updateScenario, deleteScenario } from '@/api/scenario'
import PageHeader from '@/components/PageHeader.vue'

const scenarios = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const form = ref({
  scenarioId: null,
  scenarioName: '',
  earthquakeMagnitude: 5.0,
  epicenterDistanceKm: 10,
  aftershockCount: 0,
  hasRainfall: false,
  rainfallMm: null,
  powerOutageSimulated: false,
  createdBy: 'admin'
})

const rules = {
  scenarioName: [{ required: true, message: '请输入场景名称', trigger: 'blur' }],
  createdBy: [{ required: true, message: '请输入创建人', trigger: 'blur' }]
}

const loadData = async () => {
  try {
    const res = await getScenarios()
    scenarios.value = res.data || []
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const handleAdd = () => {
  isEdit.value = false
  form.value = {
    scenarioId: null,
    scenarioName: '',
    earthquakeMagnitude: 5.0,
    epicenterDistanceKm: 10,
    aftershockCount: 0,
    hasRainfall: false,
    rainfallMm: null,
    powerOutageSimulated: false,
    createdBy: 'admin'
  }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该场景吗?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteScenario(row.scenarioId)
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
      await updateScenario(form.value.scenarioId, form.value)
      ElMessage.success('更新成功')
    } else {
      await createScenario(form.value)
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

const adjustMagnitude = (delta) => {
  const newValue = form.value.earthquakeMagnitude + delta
  if (newValue >= 0 && newValue <= 10) {
    form.value.earthquakeMagnitude = parseFloat(newValue.toFixed(1))
  }
}

const adjustDistance = (delta) => {
  const newValue = form.value.epicenterDistanceKm + delta
  if (newValue >= 0) {
    form.value.epicenterDistanceKm = newValue
  }
}

const adjustAftershock = (delta) => {
  const newValue = form.value.aftershockCount + delta
  if (newValue >= 0) {
    form.value.aftershockCount = newValue
  }
}

const adjustRainfall = (delta) => {
  const current = form.value.rainfallMm || 0
  const newValue = current + delta
  if (newValue >= 0) {
    form.value.rainfallMm = newValue
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.scenarios-container {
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

/* 场景列表 */
.scenario-list {
  padding: 16px;
}

.scenario-item {
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 16px;
  transition: all 0.3s ease;
  position: relative;
  cursor: pointer;
}

.scenario-item:last-child {
  margin-bottom: 0;
}

.scenario-item:hover {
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

.scenario-item:hover .click-indicator {
  opacity: 1;
}

.click-icon {
  font-size: 12px;
}

.click-text {
  font-size: 11px;
  color: var(--text-muted);
}

/* 场景头部 */
.scenario-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 16px;
}

.scenario-name {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.scenario-icon {
  font-size: 20px;
}

.scenario-meta {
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

/* 震级显示 */
.scenario-magnitude {
  display: flex;
  align-items: baseline;
  gap: 6px;
  padding: 12px 24px;
  border-radius: 12px;
  background: var(--danger-glow);
  border: 1px solid var(--danger-color);
}

.magnitude-value {
  font-family: var(--font-tech);
  font-size: 28px;
  font-weight: 700;
  color: var(--danger-color);
}

.magnitude-label {
  font-size: 14px;
  color: var(--danger-color);
  opacity: 0.8;
}

/* 场景详情 */
.scenario-details {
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
  padding: 4px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 600;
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

.status-danger {
  background: var(--danger-glow);
  color: var(--danger-color);
  border: 1px solid var(--danger-color);
}

.rainfall-value {
  color: var(--primary-color);
  font-size: 12px;
}

/* 操作按钮 */
.scenario-actions {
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
.magnitude-display,
.distance-display,
.aftershock-display,
.rainfall-display {
  font-family: var(--font-tech);
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
  padding: 0 16px;
  min-width: 60px;
  text-align: center;
}

.magnitude-unit,
.distance-unit,
.aftershock-unit,
.rainfall-unit {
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
  .scenario-details {
    flex-direction: column;
    gap: 16px;
  }

  .detail-group {
    width: 100%;
  }

  .scenario-magnitude {
    margin-top: 12px;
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