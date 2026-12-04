<template>
  <div class="layout-container">
    <!-- 科技感背景 -->
    <div class="tech-bg">
      <div class="grid-overlay"></div>
    </div>

    <!-- 侧边栏 -->
    <aside class="sidebar">
      <div class="sidebar-header">
        <div class="logo-section">
          <img src="/logo.png" alt="系统Logo" class="sidebar-logo" />
          <div class="logo-text">
            <h1>DR SYSTEM</h1>
            <p>灾备演练管理</p>
          </div>
        </div>
      </div>

      <nav class="sidebar-nav">
        <div class="nav-section">
          <div class="nav-section-title">主导航</div>
          <el-menu
            :default-active="activeMenu"
            router
            class="tech-menu"
            :collapse="false"
          >
            <el-menu-item
              v-for="menu in filteredMenus"
              :key="menu.path"
              :index="menu.path"
              class="tech-menu-item"
            >
              <div class="menu-icon-wrapper">
                <component :is="menu.icon" class="menu-icon" />
              </div>
              <template #title>
                <span class="menu-title">{{ menu.title }}</span>
              </template>
              <div class="menu-indicator"></div>
            </el-menu-item>
          </el-menu>
        </div>
      </nav>

      <div class="sidebar-footer">
        <div class="system-status">
          <div class="status-dot online"></div>
          <span>系统运行正常</span>
        </div>
      </div>
    </aside>

    <!-- 主内容区 -->
    <div class="main-wrapper">
      <!-- 头部 -->
      <header class="header">
        <div class="header-left">
          <h2 class="page-title">{{ pageTitle }}</h2>
          <div class="breadcrumb">
            <router-link to="/home" class="breadcrumb-item breadcrumb-home">首页</router-link>
            <span class="breadcrumb-separator">/</span>
            <span class="breadcrumb-item active">{{ pageTitle }}</span>
          </div>
        </div>

        <div class="header-right">
          <div class="header-time">
            <div class="time-display">{{ currentTime }}</div>
            <div class="date-display">{{ currentDate }}</div>
          </div>

          <div class="header-divider"></div>

          <div class="user-section">
            <div class="role-avatar-wrapper">
              <img v-if="user?.role === 'admin'" src="/avatar.jpg" alt="管理员头像" class="role-avatar" />
              <span v-else class="role-icon">{{ '👷' }}</span>
            </div>

            <div class="user-info">
              <span class="user-name">{{ user?.realName || user?.username }}</span>
              <span class="user-welcome">欢迎回来</span>
            </div>

            <el-button type="danger" class="logout-btn" @click="handleLogout">
              <span>退出系统</span>
            </el-button>
          </div>
        </div>
      </header>

      <!-- 内容区 -->
      <main class="main-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, watch, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { getMenusByRole } from '@/utils/permissions'
import {
  Monitor,
  Document,
  Setting,
  VideoPlay,
  DataLine,
  FolderOpened,
  Trophy,
  Warning,
  User,
  HomeFilled
} from '@element-plus/icons-vue'

// 图标映射
const iconMap = {
  Monitor,
  Document,
  Setting,
  VideoPlay,
  DataLine,
  FolderOpened,
  Trophy,
  Warning,
  User,
  HomeFilled
}

const route = useRoute()
const router = useRouter()

const user = ref(JSON.parse(localStorage.getItem('user') || '{}'))
const currentTime = ref('')
const currentDate = ref('')

// 更新时间
const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleTimeString('zh-CN', { hour12: false })
  currentDate.value = now.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    weekday: 'long'
  })
}

let timeInterval = null

onMounted(() => {
  updateTime()
  timeInterval = setInterval(updateTime, 1000)
})

onUnmounted(() => {
  if (timeInterval) {
    clearInterval(timeInterval)
  }
})

// 监听localStorage变化
watch(
  () => localStorage.getItem('user'),
  (newVal) => {
    if (newVal) {
      user.value = JSON.parse(newVal)
    }
  }
)

// 根据角色过滤菜单
const filteredMenus = computed(() => {
  const menus = getMenusByRole(user.value?.role)
  return menus.map(menu => ({
    ...menu,
    icon: iconMap[menu.icon]
  }))
})

const activeMenu = computed(() => {
  if (route.path.startsWith('/drills/')) {
    return '/drills'
  }
  if (route.path === '/home') {
    return '/home'
  }
  return route.path
})

const pageTitle = computed(() => {
  const menu = filteredMenus.value.find(m => m.path === route.path)
  if (menu) return menu.title

  if (route.path.startsWith('/drills/')) {
    return '演练详情'
  }

  return '地震灾备演练系统'
})

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '系统提示', {
    confirmButtonText: '确定退出',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    router.push('/login')
  }).catch(() => {})
}
</script>

<style scoped>
/* 布局容器 */
.layout-container {
  display: flex;
  min-height: 100vh;
  background: var(--bg-primary);
  position: relative;
}

/* 科技背景 */
.tech-bg {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 0;
}

.grid-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image:
    linear-gradient(rgba(0, 212, 255, 0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(0, 212, 255, 0.03) 1px, transparent 1px);
  background-size: 50px 50px;
}

/* 侧边栏 */
.sidebar {
  width: 260px;
  background: linear-gradient(180deg, var(--bg-secondary) 0%, var(--bg-primary) 100%);
  border-right: 1px solid var(--border-color);
  display: flex;
  flex-direction: column;
  position: relative;
  z-index: 10;
  box-shadow: 4px 0 20px rgba(0, 0, 0, 0.3);
}

.sidebar::before {
  content: '';
  position: absolute;
  top: 0;
  right: 0;
  width: 1px;
  height: 100%;
  background: linear-gradient(180deg,
    var(--primary-color) 0%,
    transparent 50%,
    var(--warning-color) 100%);
  opacity: 0.3;
}

.sidebar-header {
  padding: 24px 20px;
  border-bottom: 1px solid var(--border-color);
}

.logo-section {
  display: flex;
  align-items: center;
  gap: 16px;
}

.sidebar-logo {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid var(--primary-color);
  box-shadow: 0 0 15px var(--primary-glow);
}

.logo-text h1 {
  font-family: var(--font-tech);
  font-size: 16px;
  font-weight: 700;
  color: var(--primary-color);
  margin: 0;
  letter-spacing: 2px;
  text-shadow: 0 0 10px var(--primary-glow);
}

.logo-text p {
  font-size: 12px;
  color: var(--text-secondary);
  margin: 4px 0 0 0;
  letter-spacing: 1px;
}

/* 导航 */
.sidebar-nav {
  flex: 1;
  overflow-y: auto;
  padding: 16px 0;
}

.nav-section-title {
  padding: 8px 20px;
  font-size: 11px;
  color: var(--text-muted);
  text-transform: uppercase;
  letter-spacing: 2px;
  font-weight: 600;
}

.tech-menu {
  border: none;
  background: transparent;
}

.tech-menu-item {
  margin: 4px 12px;
  border-radius: 8px;
  position: relative;
  transition: all 0.3s ease;
  height: 48px;
  display: flex;
  align-items: center;
}

.tech-menu-item:hover {
  background: var(--bg-card-hover);
}

.tech-menu-item.is-active {
  background: linear-gradient(90deg, var(--primary-glow), transparent);
  border-left: 3px solid var(--primary-color);
}

.menu-icon-wrapper {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-card);
  border-radius: 8px;
  margin-right: 12px;
  transition: all 0.3s ease;
}

.tech-menu-item.is-active .menu-icon-wrapper {
  background: var(--gradient-primary);
}

.menu-icon {
  font-size: 18px;
  color: var(--text-secondary);
  transition: all 0.3s ease;
}

.tech-menu-item.is-active .menu-icon {
  color: var(--bg-primary);
}

.menu-title {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-secondary);
  transition: all 0.3s ease;
}

.tech-menu-item.is-active .menu-title {
  color: var(--text-primary);
  font-weight: 600;
}

.menu-indicator {
  position: absolute;
  right: 16px;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--text-muted);
  opacity: 0;
  transition: all 0.3s ease;
}

.tech-menu-item.is-active .menu-indicator {
  background: var(--primary-color);
  opacity: 1;
  box-shadow: 0 0 10px var(--primary-color);
}

/* 页脚 */
.sidebar-footer {
  padding: 20px;
  border-top: 1px solid var(--border-color);
}

.system-status {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: var(--text-secondary);
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  animation: status-blink 2s ease-in-out infinite;
}

.status-dot.online {
  background: var(--success-color);
  box-shadow: 0 0 10px var(--success-color);
}

@keyframes status-blink {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.5;
  }
}

/* 主内容区 */
.main-wrapper {
  flex: 1;
  display: flex;
  flex-direction: column;
  position: relative;
  z-index: 1;
}

/* 头部 */
.header {
  height: 80px;
  background: var(--bg-secondary);
  border-bottom: 1px solid var(--border-color);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 32px;
  position: relative;
}

.header::before {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 1px;
  background: linear-gradient(90deg,
    transparent 0%,
    var(--border-color) 50%,
    transparent 100%);
}

.header-left {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.page-title {
  font-family: var(--font-tech);
  font-size: 24px;
  font-weight: 700;
  color: var(--text-primary);
  margin: 0;
  letter-spacing: 2px;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.3);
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

.breadcrumb-home {
  color: var(--primary-color);
  cursor: pointer;
  text-decoration: none;
  transition: all 0.3s ease;
}

.breadcrumb-home:hover {
  color: var(--primary-glow);
  text-shadow: 0 0 10px var(--primary-glow);
}

.breadcrumb-item.active {
  color: var(--primary-color);
}

.breadcrumb-separator {
  color: var(--text-muted);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 24px;
}

.header-time {
  text-align: right;
}

.time-display {
  font-family: var(--font-tech);
  font-size: 20px;
  font-weight: 700;
  color: var(--primary-color);
  text-shadow: 0 0 10px var(--primary-glow);
  letter-spacing: 2px;
}

.date-display {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 2px;
}

.header-divider {
  width: 1px;
  height: 48px;
  background: linear-gradient(180deg, transparent, var(--border-color), transparent);
}

.user-section {
  display: flex;
  align-items: center;
  gap: 16px;
}

.role-tag {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  padding: 6px 12px;
  font-size: 12px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.role-avatar-wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
}

.role-icon {
  font-size: 28px;
}

.role-avatar {
  width: 40px !important;
  height: 40px !important;
  border-radius: 50% !important;
  object-fit: cover !important;
  border: 2px solid var(--primary-color) !important;
  flex-shrink: 0;
  box-shadow: 0 0 15px var(--primary-glow);
}

.user-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.user-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
}

.user-welcome {
  font-size: 11px;
  color: var(--text-muted);
}

.logout-btn {
  background: transparent;
  border: 1px solid var(--danger-color);
  color: var(--danger-color);
  padding: 8px 16px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 600;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 6px;
}

.logout-btn:hover {
  background: var(--danger-color);
  color: white;
  box-shadow: 0 4px 20px var(--danger-glow);
}

/* 内容区 */
.main-content {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
  background: var(--bg-primary);
}
</style>
