<template>
  <div class="drill-detail-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <span class="header-icon">📋</span>
        <div>
          <h2>演练详情</h2>
          <div class="breadcrumb">
            <span class="breadcrumb-item">演练管理</span>
            <span class="breadcrumb-separator">/</span>
            <span class="breadcrumb-item active">{{ drillInfo?.drillName || '详情' }}</span>
          </div>
        </div>
      </div>
      <div class="header-right">
        <el-button class="tech-button-secondary" @click="goBack">
          <span class="btn-icon">←</span>
          返回列表
        </el-button>
      </div>
    </div>

    <!-- 演练信息卡片 -->
    <div class="content-card" v-if="drillInfo">
      <div class="card-header">
        <span class="card-title">演练信息</span>
        <div class="drill-status-badge" :class="getStatusClass(drillInfo.drillStatus)">
          <span class="status-dot"></span>
          {{ getStatusText(drillInfo.drillStatus) }}
        </div>
      </div>

      <div class="drill-info-grid">
        <div class="info-item">
          <span class="info-label">演练ID</span>
          <span class="info-value">{{ drillInfo.drillId }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">场景名称</span>
          <span class="info-value">{{ drillInfo.scenarioName }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">集群名称</span>
          <span class="info-value">{{ drillInfo.configName }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">负责人</span>
          <span class="info-value">{{ drillInfo.assignee || '-' }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">开始时间</span>
          <span class="info-value">{{ drillInfo.drillStartTime }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">结束时间</span>
          <span class="info-value">{{ drillInfo.drillEndTime || '-' }}</span>
        </div>
        <div class="info-item rto-item">
          <span class="info-label">RTO</span>
          <div class="rto-content">
            <span class="rto-value">{{ drillInfo.rtoActualSec || 0 }}<span class="rto-unit">秒</span></span>
            <span class="rto-target">/ {{ drillInfo.rtoTargetSec }}秒</span>
          </div>
        </div>
        <div class="info-item rpo-item">
          <span class="info-label">RPO</span>
          <div class="rpo-content">
            <span class="rpo-value">{{ drillInfo.rpoActualSec || 0 }}<span class="rpo-unit">秒</span></span>
            <span class="rpo-target">/ {{ drillInfo.rpoTargetSec }}秒</span>
          </div>
        </div>
        <div class="info-item score-item">
          <span class="info-label">演练得分</span>
          <div class="score-content" :class="getScoreClass(drillInfo.drillScore)">
            <span class="score-value">{{ drillInfo.drillScore || 'N/A' }}</span>
            <span class="score-label">分</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 应急任务卡片 -->
    <div class="content-card">
      <div class="card-header">
        <span class="card-title">应急任务</span>
        <span class="task-count">共 {{ tasks.length }} 项任务</span>
      </div>

      <div class="task-list">
        <div v-for="task in tasks" :key="task.taskId" class="task-item">
          <div class="task-header">
            <div class="task-info">
              <span class="task-id">#{{ task.taskId }}</span>
              <span class="task-type">{{ task.taskTypeName }}</span>
            </div>
            <div class="task-status-badge" :class="getTaskStatusClass(task.taskStatus)">
              <span class="status-dot"></span>
              {{ getTaskStatusText(task.taskStatus) }}
            </div>
          </div>

          <div class="task-details">
            <div class="detail-row">
              <span class="detail-label">负责人</span>
              <span class="detail-value">{{ task.assignedTo || '-' }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">指派时间</span>
              <span class="detail-value">{{ task.assignedAt || '-' }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">完成时间</span>
              <span class="detail-value">{{ task.completedAt || '-' }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">响应耗时</span>
              <span class="detail-value">{{ task.responseTimeSec || '-' }}秒</span>
            </div>
            <div class="detail-row" v-if="task.taskResult">
              <span class="detail-label">处理结果</span>
              <span class="detail-value result">{{ task.taskResult }}</span>
            </div>
          </div>

          <div class="task-actions" v-if="drillInfo?.drillStatus === 'running' && (task.taskStatus === 'pending' || task.taskStatus === 'processing')">
            <el-button class="action-btn complete" @click="handleCompleteTask(task)">
              <span class="btn-icon">✓</span>
              完成任务
            </el-button>
          </div>
        </div>

        <div v-if="tasks.length === 0" class="empty-state">
          <span class="empty-icon">📋</span>
          <p>暂无任务数据</p>
        </div>
      </div>
    </div>

    <!-- 完成任务对话框 -->
    <el-dialog v-model="taskDialogVisible" title="完成任务" width="500px" class="tech-dialog">
      <el-form :model="taskForm" :rules="taskRules" ref="taskFormRef" label-width="100px" class="tech-form">
        <el-form-item label="处理结果" prop="taskResult">
          <el-input v-model="taskForm.taskResult" type="textarea" :rows="4" placeholder="请输入处理结果" class="tech-input" />
        </el-form-item>
        <el-form-item label="响应耗时(秒)" prop="responseTimeSec">
          <el-input-number v-model="taskForm.responseTimeSec" :min="1" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="taskDialogVisible = false" class="tech-button-secondary">取消</el-button>
        <el-button type="primary" @click="handleTaskSubmit" class="tech-button">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getDrillById } from '@/api/drill'
import { completeTask } from '@/api/task'


const router = useRouter()
const route = useRoute()
const drillInfo = ref(null)
const tasks = ref([])
const taskDialogVisible = ref(false)
const taskFormRef = ref(null)
const taskForm = ref({
  taskId: null,
  taskResult: '',
  responseTimeSec: 60
})

const taskRules = {
  taskResult: [{ required: true, message: '请输入处理结果', trigger: 'blur' }],
  responseTimeSec: [{ required: true, message: '请输入响应耗时', trigger: 'blur' }]
}

const loadData = async () => {
  try {
    const res = await getDrillById(route.params.id)
    drillInfo.value = res.data.drillInfo
    tasks.value = res.data.tasks || []
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const goBack = () => {
  router.push('/drills')
}

const handleCompleteTask = (row) => {
  taskForm.value = {
    taskId: row.taskId,
    taskResult: '',
    responseTimeSec: 60
  }
  taskDialogVisible.value = true
}

const handleTaskSubmit = async () => {
  try {
    await taskFormRef.value.validate()
    await completeTask(taskForm.value.taskId, taskForm.value)
    ElMessage.success('任务完成')
    taskDialogVisible.value = false
    loadData()
  } catch (error) {
    if (error !== false) {
      ElMessage.error('操作失败')
    }
  }
}

const getScoreClass = (score) => {
  if (score >= 90) return 'score-excellent'
  if (score >= 75) return 'score-good'
  if (score >= 60) return 'score-average'
  return 'score-poor'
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
  const map = { pending: '待开始', running: '进行中', success: '成功', failed: '失败' }
  return map[status] || status
}

const getTaskStatusClass = (status) => {
  const map = {
    pending: 'task-status-pending',
    processing: 'task-status-processing',
    completed: 'task-status-completed',
    timeout: 'task-status-timeout'
  }
  return map[status] || 'task-status-unknown'
}

const getTaskStatusText = (status) => {
  const map = { pending: '待处理', processing: '处理中', completed: '已完成', timeout: '超时' }
  return map[status] || status
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.drill-detail-container {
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
  position: relative;
  overflow: hidden;
}

.page-header::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: var(--gradient-primary);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-icon {
  font-size: 28px;
}

.page-header h2 {
  font-family: var(--font-tech);
  font-size: 22px;
  font-weight: 700;
  color: var(--text-primary);
  margin: 0 0 4px 0;
  letter-spacing: 2px;
}

.breadcrumb {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
}

.breadcrumb-item {
  color: var(--text-muted);
}

.breadcrumb-item.active {
  color: var(--primary-color);
}

.breadcrumb-separator {
  color: var(--text-muted);
}

.header-right {
  display: flex;
  gap: 12px;
}

.btn-icon {
  font-size: 14px;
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
  background: var(--bg-secondary);
  border-bottom: 1px solid var(--border-color);
}

.card-title {
  font-family: var(--font-tech);
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  letter-spacing: 1px;
}

.task-count {
  font-size: 13px;
  color: var(--text-secondary);
}

/* 演练信息网格 */
.drill-info-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  padding: 24px;
}

.info-item {
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 20px;
  transition: all 0.3s ease;
}

.info-item:hover {
  border-color: var(--primary-color);
  box-shadow: var(--shadow-glow);
}

.info-label {
  display: block;
  font-size: 11px;
  color: var(--text-muted);
  text-transform: uppercase;
  letter-spacing: 2px;
  margin-bottom: 8px;
}

.info-value {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

/* RTO/RPO样式 */
.rto-content, .rpo-content {
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.rto-value, .rpo-value {
  font-family: var(--font-tech);
  font-size: 28px;
  font-weight: 700;
  color: var(--primary-color);
}

.rto-unit, .rpo-unit {
  font-size: 12px;
  color: var(--text-muted);
}

.rto-target, .rpo-target {
  font-size: 14px;
  color: var(--text-secondary);
}

/* 得分样式 */
.score-content {
  display: flex;
  align-items: baseline;
  gap: 6px;
  padding: 12px 20px;
  border-radius: 12px;
  width: fit-content;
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

/* 演练状态徽章 */
.drill-status-badge {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  border-radius: 12px;
  font-size: 13px;
  font-weight: 600;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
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

/* 任务列表 */
.task-list {
  padding: 16px;
}

.task-item {
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 16px;
  transition: all 0.3s ease;
}

.task-item:last-child {
  margin-bottom: 0;
}

.task-item:hover {
  border-color: var(--primary-color);
  transform: translateY(-2px);
}

.task-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.task-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.task-id {
  font-family: var(--font-tech);
  font-size: 14px;
  color: var(--primary-color);
}

.task-type {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
}

/* 任务状态徽章 */
.task-status-badge {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 14px;
  border-radius: 10px;
  font-size: 12px;
  font-weight: 600;
}

.task-status-pending {
  background: var(--danger-glow);
  color: var(--danger-color);
  border: 1px solid var(--danger-color);
}
.task-status-pending .status-dot { background: var(--danger-color); }

.task-status-processing {
  background: var(--warning-glow);
  color: var(--warning-color);
  border: 1px solid var(--warning-color);
}
.task-status-processing .status-dot { 
  background: var(--warning-color);
  animation: status-blink 1s ease-in-out infinite;
}

.task-status-completed {
  background: var(--success-glow);
  color: var(--success-color);
  border: 1px solid var(--success-color);
}
.task-status-completed .status-dot { background: var(--success-color); }

.task-status-timeout {
  background: var(--bg-card);
  color: var(--text-muted);
  border: 1px solid var(--border-color);
}
.task-status-timeout .status-dot { background: var(--text-muted); }

/* 任务详情 */
.task-details {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.detail-row {
  display: flex;
  gap: 12px;
}

.detail-label {
  font-size: 12px;
  color: var(--text-muted);
  text-transform: uppercase;
  letter-spacing: 1px;
  width: 80px;
}

.detail-value {
  font-size: 14px;
  color: var(--text-secondary);
  font-weight: 500;
}

.detail-value.result {
  color: var(--text-primary);
}

/* 任务操作 */
.task-actions {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid var(--border-color);
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  transition: all 0.3s ease;
}

.action-btn.complete {
  background: var(--gradient-primary);
  color: var(--bg-primary);
  border: none;
}

.action-btn.complete:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 20px var(--primary-glow);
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
  border: 1px solid var(--border-color);
  border-radius: 16px;
}

.tech-dialog :deep(.el-dialog__header) {
  background: var(--bg-secondary);
  border-bottom: 1px solid var(--border-color);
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
@media (max-width: 1200px) {
  .drill-info-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .drill-info-grid {
    grid-template-columns: 1fr;
  }

  .task-details {
    grid-template-columns: 1fr;
  }
}
</style>