<template>
  <div class="users-container">
    <!-- 页面头部 -->
    <PageHeader icon="👥" title="用户管理">
      <template #actions>
        <el-button class="tech-button" @click="handleAdd">
          <span class="btn-icon">➕</span>
          新增用户
        </el-button>
      </template>
    </PageHeader>

    <!-- 用户列表 -->
    <div class="content-card">
      <div class="user-list">
        <div v-for="user in userList" :key="user.userId" class="user-item">
          <div class="user-header">
            <div class="user-info">
              <div class="user-avatar">
                <span class="avatar-icon">{{ user.role === 'admin' ? '👑' : '👤' }}</span>
              </div>
              <div class="user-details">
                <div class="user-name">{{ user.realName || user.username }}</div>
                <div class="user-meta">
                  <span class="meta-item">
                    <span class="meta-icon">🔗</span>
                    ID: {{ user.userId }}
                  </span>
                  <span class="meta-item">
                    <span class="meta-icon">📧</span>
                    {{ user.email || '未设置邮箱' }}
                  </span>
                </div>
              </div>
            </div>
            <div class="user-status">
              <span class="role-badge" :class="user.role === 'admin' ? 'role-admin' : 'role-responder'">
                {{ user.role === 'admin' ? '管理员' : '应急响应人员' }}
              </span>
              <span class="status-badge" :class="user.status === 1 ? 'status-active' : 'status-disabled'">
                <span class="status-dot"></span>
                {{ user.status === 1 ? '启用' : '禁用' }}
              </span>
            </div>
          </div>

          <div class="user-details-row">
            <div class="detail-item">
              <span class="detail-label">用户名</span>
              <span class="detail-value">{{ user.username }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">手机号</span>
              <span class="detail-value">{{ user.phone || '未设置' }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">创建时间</span>
              <span class="detail-value">{{ user.createdAt }}</span>
            </div>
          </div>

          <div class="user-actions">
            <el-button size="small" class="action-btn edit" @click="handleEdit(user)">
              <span class="btn-icon">✏️</span>
              编辑
            </el-button>
            <el-button size="small" class="action-btn" :class="user.status === 1 ? 'disable' : 'enable'" @click="handleToggleStatus(user)">
              <span class="btn-icon">{{ user.status === 1 ? '🔒' : '�' }}</span>
              {{ user.status === 1 ? '禁用' : '启用' }}
            </el-button>
          </div>
        </div>

        <div v-if="userList.length === 0" class="empty-state">
          <span class="empty-icon">👥</span>
          <p>暂无用户数据</p>
        </div>
      </div>
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑用户' : '新增用户'" width="500px" class="tech-dialog">
      <el-form :model="userForm" :rules="rules" ref="userFormRef" label-width="80px" class="tech-form">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="userForm.username" :disabled="isEdit" placeholder="请输入用户名" class="tech-input" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="userForm.password" type="password" :placeholder="isEdit ? '留空则不修改' : '请输入密码'" class="tech-input" />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="userForm.realName" placeholder="请输入真实姓名" class="tech-input" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="userForm.email" placeholder="请输入邮箱" class="tech-input" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="userForm.phone" placeholder="请输入手机号" class="tech-input" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="userForm.role" placeholder="请选择角色" class="tech-select" style="width: 100%">
            <el-option label="应急响应人员" value="responder" />
            <el-option label="系统管理员" value="admin" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status" v-if="isEdit">
          <el-select v-model="userForm.status" placeholder="请选择状态" class="tech-select" style="width: 100%">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUserList, addUser, updateUser, deleteUser } from '@/api/user'
import PageHeader from '@/components/PageHeader.vue'

const userList = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const userFormRef = ref(null)

const userForm = reactive({
  userId: null,
  username: '',
  password: '',
  realName: '',
  email: '',
  phone: '',
  role: 'responder',
  status: 1
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

const loadUsers = async () => {
  try {
    const res = await getUserList()
    if (res.code === 200) {
      userList.value = res.data
    }
  } catch (error) {
    ElMessage.error('加载用户列表失败')
  }
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(userForm, {
    userId: null,
    username: '',
    password: '',
    realName: '',
    email: '',
    phone: '',
    role: 'responder',
    status: 1
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(userForm, { ...row, password: '' })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await userFormRef.value.validate()
  try {
    const res = isEdit.value ? await updateUser(userForm) : await addUser(userForm)
    if (res.code === 200) {
      ElMessage.success(isEdit.value ? '更新成功' : '添加成功')
      dialogVisible.value = false
      loadUsers()
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该用户吗？此操作不可恢复！', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'danger'
  }).then(async () => {
    try {
      const res = await deleteUser(row.userId)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadUsers()
      } else {
        ElMessage.error(res.message)
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

const handleToggleStatus = (user) => {
  const newStatus = user.status === 1 ? 0 : 1
  const actionText = newStatus === 0 ? '禁用' : '启用'
  ElMessageBox.confirm(`确定要${actionText}用户"${user.realName || user.username}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: newStatus === 0 ? 'warning' : 'info'
  }).then(async () => {
    try {
      const res = await updateUser({ userId: user.userId, status: newStatus })
      if (res.code === 200) {
        ElMessage.success(`${actionText}成功`)
        loadUsers()
      } else {
        ElMessage.error(res.message)
      }
    } catch (error) {
      ElMessage.error(`${actionText}失败`)
    }
  }).catch(() => {})
}

onMounted(() => {
  loadUsers()
})
</script>

<style scoped>
.users-container {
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

/* 用户列表 */
.user-list {
  padding: 16px;
}

.user-item {
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 16px;
  transition: all 0.3s ease;
  position: relative;
}

.user-item:last-child {
  margin-bottom: 0;
}

.user-item:hover {
  border-color: var(--primary-color);
  transform: translateY(-2px);
  box-shadow: var(--shadow-glow);
}

/* 用户头部 */
.user-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 16px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-avatar {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: var(--bg-card);
  border: 2px solid var(--border-color);
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-icon {
  font-size: 24px;
}

.user-details {
  flex: 1;
}

.user-name {
  font-size: 18px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.user-meta {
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

/* 用户状态 */
.user-status {
  display: flex;
  gap: 8px;
}

.role-badge {
  padding: 6px 16px;
  border-radius: 12px;
  font-size: 13px;
  font-weight: 600;
}

.role-admin {
  background: var(--danger-glow);
  color: var(--danger-color);
  border: 1px solid var(--danger-color);
}

.role-responder {
  background: var(--primary-glow);
  color: var(--primary-color);
  border: 1px solid var(--primary-color);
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

.status-active {
  background: var(--success-glow);
  color: var(--success-color);
  border: 1px solid var(--success-color);
}
.status-active .status-dot { background: var(--success-color); }

.status-disabled {
  background: var(--bg-card);
  color: var(--text-muted);
  border: 1px solid var(--border-color);
}
.status-disabled .status-dot { background: var(--text-muted); }

/* 用户详情行 */
.user-details-row {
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
.user-actions {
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

.action-btn.disable {
  background: rgba(255, 69, 0, 0.1);
  color: #ff4500;
  border: 1px solid #ff4500;
}

.action-btn.disable:hover {
  background: #ff4500;
  color: white;
}

.action-btn.enable {
  background: var(--success-glow);
  color: var(--success-color);
  border: 1px solid var(--success-color);
}

.action-btn.enable:hover {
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

/* 响应式 */
@media (max-width: 768px) {
  .user-details-row {
    flex-direction: column;
    gap: 16px;
  }

  .user-status {
    flex-direction: column;
    gap: 8px;
    margin-top: 12px;
  }
}
</style>