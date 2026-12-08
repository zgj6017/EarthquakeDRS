<template>
  <div class="login-wrapper">
    <!-- 科技背景 -->
    <div class="tech-background">
      <div class="grid-lines"></div>
      <div class="glow-orb orb-1"></div>
      <div class="glow-orb orb-2"></div>
      <div class="glow-orb orb-3"></div>
    </div>

    <div class="login-container">
      <!-- 左侧品牌区域 -->
      <div class="left-section">
        <div class="brand-content">
          <!-- Logo区域 -->
          <div class="logo-container">
            <img src="/logo.png" alt="系统Logo" class="logo-image" @click="openLogoPreview" />
          </div>

          <h1 class="brand-title">地震灾备演练系统</h1>
          <p class="brand-subtitle">DR DISASTER RECOVERY SYSTEM</p>

          <div class="carousel-3d-container">
            <div class="carousel-3d" :style="carouselStyle">
              <div
                v-for="(img, index) in carouselImages"
                :key="index"
                class="carousel-3d-item"
                :style="getItemStyle(index)"
                @click="openPreview(index)"
              >
                <img :src="img" :alt="'轮播图' + (index + 1)" class="carousel-3d-image" />
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 图片预览弹窗 -->
      <div v-if="previewVisible" class="image-preview-overlay" @click="closePreview">
        <div class="image-preview-container" @click.stop>
          <img :src="previewImage" alt="预览图片" class="preview-image" />
        </div>
      </div>

      <!-- 右侧登录表单 -->
      <div class="right-section">
        <div class="login-box">
          <!-- 标题区 -->
          <div class="login-header">
            <div class="header-decoration">
              <div class="deco-line"></div>
              <div class="deco-dot"></div>
              <div class="deco-line"></div>
            </div>
            <h2>{{ isLogin ? '系统登录' : '用户注册' }}</h2>
            <p class="login-tip">{{ isLogin ? '请输入您的账号信息以继续' : '创建新的系统账户' }}</p>
          </div>

          <!-- 登录表单 -->
          <el-form
            :model="loginForm"
            :rules="rules"
            ref="loginFormRef"
            class="login-form"
            v-if="isLogin"
          >
            <el-form-item prop="username">
              <div class="input-wrapper">
                <span class="input-icon">👤</span>
                <el-input
                  v-model="loginForm.username"
                  placeholder="请输入用户名"
                  size="large"
                  class="tech-input"
                />
              </div>
            </el-form-item>

            <el-form-item prop="password">
              <div class="input-wrapper">
                <span class="input-icon">🔒</span>
                <el-input
                  v-model="loginForm.password"
                  type="password"
                  placeholder="请输入密码"
                  size="large"
                  show-password
                  class="tech-input"
                  @keyup.enter="handleLogin"
                />
              </div>
            </el-form-item>

            <el-form-item>
              <el-button
                type="primary"
                size="large"
                @click="handleLogin"
                class="login-button"
                :loading="loading"
              >
                <span class="btn-text">登 录 系 统</span>
                <span class="btn-arrow">→</span>
              </el-button>
            </el-form-item>
          </el-form>

          <!-- 注册表单 -->
          <el-form
            :model="registerForm"
            :rules="registerRules"
            ref="registerFormRef"
            class="login-form register-form"
            v-else
          >
            <div class="form-row">
              <el-form-item prop="username" class="form-col">
                <div class="input-wrapper">
                  <span class="input-icon">👤</span>
                  <el-input
                    v-model="registerForm.username"
                    placeholder="用户名"
                    size="large"
                    class="tech-input"
                  />
                </div>
              </el-form-item>
              <el-form-item prop="realName" class="form-col">
                <div class="input-wrapper">
                  <span class="input-icon">📛</span>
                  <el-input
                    v-model="registerForm.realName"
                    placeholder="真实姓名"
                    size="large"
                    class="tech-input"
                  />
                </div>
              </el-form-item>
            </div>

            <div class="form-row">
              <el-form-item prop="password" class="form-col">
                <div class="input-wrapper">
                  <span class="input-icon">🔒</span>
                  <el-input
                    v-model="registerForm.password"
                    type="password"
                    placeholder="密码"
                    size="large"
                    show-password
                    class="tech-input"
                  />
                </div>
              </el-form-item>
              <el-form-item prop="role" class="form-col">
                <div class="input-wrapper">
                  <span class="input-icon">🎭</span>
                  <el-select
                    v-model="registerForm.role"
                    placeholder="角色"
                    size="large"
                    class="role-select"
                  >
                    <el-option label="应急响应人员" value="responder">
                      <span>👷 应急响应人员</span>
                    </el-option>
                    <el-option label="系统管理员" value="admin">
                      <span>🔐 系统管理员</span>
                    </el-option>
                  </el-select>
                </div>
              </el-form-item>
            </div>

            <div class="form-row">
              <el-form-item prop="email" class="form-col">
                <div class="input-wrapper">
                  <span class="input-icon">📧</span>
                  <el-input
                    v-model="registerForm.email"
                    placeholder="邮箱"
                    size="large"
                    class="tech-input"
                  />
                </div>
              </el-form-item>
              <el-form-item prop="phone" class="form-col">
                <div class="input-wrapper">
                  <span class="input-icon">📱</span>
                  <el-input
                    v-model="registerForm.phone"
                    placeholder="手机号"
                    size="large"
                    class="tech-input"
                  />
                </div>
              </el-form-item>
            </div>

            <el-form-item>
              <el-button
                type="primary"
                size="large"
                @click="handleRegister"
                class="login-button"
              >
                <span class="btn-text">注 册 账 号</span>
                <span class="btn-arrow">→</span>
              </el-button>
            </el-form-item>
          </el-form>

          <!-- 切换模式 -->
          <div class="toggle-mode">
            <span v-if="isLogin">还没有账号？</span>
            <span v-else>已有账号？</span>
            <el-button type="primary" link @click="toggleMode" class="toggle-link">
              {{ isLogin ? '立即注册' : '去登录' }}
            </el-button>
          </div>

          <!-- 演示账号 -->
          <div class="demo-accounts" v-if="isLogin">
            <div class="demo-header">
              <span class="demo-label">演示账号</span>
            </div>
            <div class="demo-grid">
              <div class="demo-item" @click="fillDemo('admin', 'admin')">
                <img src="/avatar.jpg" alt="管理员" class="demo-avatar" />
                <div class="demo-info">
                  <div class="demo-role">管理员</div>
                  <div class="demo-cred">admin / admin</div>
                </div>
              </div>
              <div class="demo-item" @click="fillDemo('zhangsan', 'admin')">
                <div class="demo-icon">👷</div>
                <div class="demo-info">
                  <div class="demo-role">响应人员</div>
                  <div class="demo-cred">zhangsan / admin</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login, register } from '@/api/user'

const router = useRouter()
const loginFormRef = ref(null)
const registerFormRef = ref(null)
const isLogin = ref(true)
const loading = ref(false)

const carouselImages = [
  '/carousel1.png',
  '/carousel2.png',
  '/carousel3.png',
  '/carousel4.png',
  '/carousel5.png'
]

const currentIndex = ref(2)
const rotationAngle = ref(2 * 72)
let autoPlayTimer = null

const carouselStyle = computed(() => ({
  transform: `translateZ(-350px) rotateY(${-rotationAngle.value}deg)`
}))

const getItemStyle = (index) => {
  const angle = index * 72
  return {
    transform: `rotateY(${angle}deg) translateZ(350px)`,
    opacity: 1,
    transition: 'all 0.6s ease'
  }
}

const goToNext = () => {
  currentIndex.value = (currentIndex.value + 1) % carouselImages.length
  rotationAngle.value += 72
}

const goToIndex = (index) => {
  const len = carouselImages.length
  let diff = index - currentIndex.value
  if (diff > len / 2) diff -= len
  if (diff < -len / 2) diff += len
  currentIndex.value = index
  rotationAngle.value += diff * 72
}

const previewVisible = ref(false)
const previewImage = ref('')

const openLogoPreview = () => {
  previewImage.value = '/logo.png'
  previewVisible.value = true
}

const openPreview = (index) => {
  goToIndex(index)
  setTimeout(() => {
    previewImage.value = carouselImages[index]
    previewVisible.value = true
  }, 300)
}

const closePreview = () => {
  previewVisible.value = false
}

const startAutoPlay = () => {
  autoPlayTimer = setInterval(() => {
    goToNext()
  }, 3500)
}

const stopAutoPlay = () => {
  if (autoPlayTimer) {
    clearInterval(autoPlayTimer)
    autoPlayTimer = null
  }
}

onMounted(() => {
  startAutoPlay()
})

onUnmounted(() => {
  stopAutoPlay()
})

const loginForm = reactive({
  username: '',
  password: ''
})

const registerForm = reactive({
  username: '',
  password: '',
  realName: '',
  email: '',
  phone: '',
  role: 'responder'
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const registerRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

const toggleMode = () => {
  isLogin.value = !isLogin.value
  if (isLogin.value) {
    registerFormRef.value?.resetFields()
  } else {
    loginFormRef.value?.resetFields()
  }
}

const fillDemo = (username, password) => {
  loginForm.username = username
  loginForm.password = password
}

const handleLogin = async () => {
  await loginFormRef.value.validate()
  loading.value = true

  try {
    const res = await login(loginForm)
    if (res.code === 200) {
      localStorage.setItem('user', JSON.stringify(res.data.user))
      localStorage.setItem('token', res.data.token)
      ElMessage.success('登录成功，欢迎回来！')
      router.push('/')
    } else {
      ElMessage.error(res.msg || '登录失败')
    }
  } catch (error) {
    ElMessage.error('登录失败，请检查网络')
  } finally {
    loading.value = false
  }
}

const handleRegister = async () => {
  await registerFormRef.value.validate()
  try {
    const res = await register(registerForm)
    if (res.code === 200) {
      ElMessage.success('注册成功，请登录')
      isLogin.value = true
      registerFormRef.value.resetFields()
    } else {
      ElMessage.error(res.msg || '注册失败')
    }
  } catch (error) {
    ElMessage.error('注册失败')
  }
}
</script>

<style scoped>
.login-wrapper {
  width: 100%;
  height: 100vh;
  overflow: hidden;
  position: relative;
}

/* 科技背景 */
.tech-background {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, var(--bg-primary) 0%, var(--bg-secondary) 50%, var(--bg-primary) 100%);
  z-index: 0;
}

.grid-lines {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image:
    linear-gradient(rgba(0, 212, 255, 0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(0, 212, 255, 0.03) 1px, transparent 1px);
  background-size: 30px 30px;
  animation: grid-move 20s linear infinite;
}

@keyframes grid-move {
  0% {
    transform: perspective(500px) rotateX(60deg) translateY(0);
  }
  100% {
    transform: perspective(500px) rotateX(60deg) translateY(30px);
  }
}

.glow-orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.3;
  animation: orb-float 8s ease-in-out infinite;
}

.orb-1 {
  width: 400px;
  height: 400px;
  background: var(--primary-color);
  top: -100px;
  left: -100px;
  animation-delay: 0s;
}

.orb-2 {
  width: 300px;
  height: 300px;
  background: var(--warning-color);
  bottom: -50px;
  right: -50px;
  animation-delay: 2s;
}

.orb-3 {
  width: 200px;
  height: 200px;
  background: var(--success-color);
  top: 50%;
  left: 50%;
  animation-delay: 4s;
}

@keyframes orb-float {
  0%, 100% {
    transform: translate(0, 0);
  }
  25% {
    transform: translate(20px, -20px);
  }
  50% {
    transform: translate(-10px, 10px);
  }
  75% {
    transform: translate(-20px, -10px);
  }
}

/* 登录容器 */
.login-container {
  display: flex;
  width: 100%;
  height: 100%;
  position: relative;
  z-index: 1;
}

/* 左侧品牌区 */
.left-section {
  flex: 1.2;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  padding: 40px;
}

.brand-content {
  max-width: 500px;
  text-align: center;
  position: relative;
  z-index: 2;
}

/* Logo */
.logo-container {
  margin-bottom: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo-image {
  width: 180px;
  height: 180px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid var(--primary-color);
  box-shadow: 0 0 30px var(--primary-glow);
  animation: logo-pulse 2s ease-in-out infinite;
}

@keyframes logo-pulse {
  0%, 100% {
    box-shadow: 0 0 30px var(--primary-glow);
    transform: scale(1);
  }
  50% {
    box-shadow: 0 0 50px var(--primary-glow);
    transform: scale(1.02);
  }
}

.brand-title {
  font-family: var(--font-tech);
  font-size: 32px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 12px;
  letter-spacing: 3px;
  text-shadow: 0 2px 20px rgba(0, 0, 0, 0.5);
}

.brand-subtitle {
  font-family: var(--font-tech);
  font-size: 14px;
  color: var(--text-secondary);
  letter-spacing: 4px;
  margin-bottom: 32px;
}

.tech-divider {
  width: 60%;
  height: 2px;
  background: linear-gradient(90deg, transparent, var(--primary-color), transparent);
  margin: 32px auto;
}

/* 3D 轮播图容器 */
.carousel-3d-container {
  width: 100%;
  max-width: 800px;
  height: 350px;
  margin: 16px auto 0;
  perspective: 1500px;
  position: relative;
}

.carousel-3d-container::before {
  content: '';
  position: absolute;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  width: 70%;
  height: 80px;
  background: radial-gradient(ellipse at center, rgba(0, 212, 255, 0.15) 0%, transparent 70%);
  filter: blur(20px);
  z-index: -1;
}

.carousel-3d-container::after {
  content: '';
  position: absolute;
  bottom: 10px;
  left: 50%;
  transform: translateX(-50%);
  width: 50%;
  height: 40px;
  background: radial-gradient(ellipse at center, rgba(0, 0, 0, 0.3) 0%, transparent 70%);
  filter: blur(15px);
  z-index: -1;
}

.carousel-3d {
  width: 100%;
  height: 100%;
  position: relative;
  transform-style: preserve-3d;
  transition: transform 0.8s cubic-bezier(0.25, 0.46, 0.45, 0.94);
}

.carousel-3d-item {
  position: absolute;
  width: 500px;
  height: 300px;
  left: 50%;
  top: 50%;
  margin-left: -250px;
  margin-top: -150px;
  backface-visibility: visible;
  cursor: pointer;
  transition: all 0.6s cubic-bezier(0.25, 0.46, 0.45, 0.94);
}

.carousel-3d-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 16px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.5);
  border: 2px solid rgba(0, 212, 255, 0.3);
}

/* 右侧登录区 */
.right-section {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  position: relative;
  z-index: 2;
}

.login-box {
  width: 100%;
  max-width: 440px;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  padding: 32px 32px;
  border-radius: 16px;
  box-shadow: var(--shadow-card);
  position: relative;
}

.login-box::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: var(--gradient-primary);
}

/* 登录头部 */
.login-header {
  text-align: center;
  margin-bottom: 28px;
}

.header-decoration {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  margin-bottom: 24px;
}

.deco-line {
  width: 60px;
  height: 2px;
  background: var(--border-color);
}

.deco-dot {
  width: 8px;
  height: 8px;
  background: var(--primary-color);
  border-radius: 50%;
  box-shadow: 0 0 10px var(--primary-color);
}

.login-header h2 {
  font-family: var(--font-tech);
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 12px;
  letter-spacing: 2px;
}

.login-tip {
  color: var(--text-secondary);
  font-size: 14px;
}

.register-form {
  margin-bottom: 24px;
}

.register-form .form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.register-form .form-col {
  margin-bottom: 16px !important;
}

.register-form :deep(.el-form-item) {
  margin-bottom: 0;
}

.login-form :deep(.el-form-item) {
  margin-bottom: 14px;
}

.login-form :deep(.el-form-item__content) {
  width: 100%;
}

.input-wrapper {
  display: flex;
  align-items: center;
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: 10px;
  padding: 4px 16px;
  transition: all 0.3s ease;
  width: 100%;
}

.input-wrapper:focus-within {
  border-color: var(--primary-color);
  box-shadow: 0 0 20px var(--primary-glow);
}

.input-icon {
  font-size: 20px;
  margin-right: 12px;
  flex-shrink: 0;
}

.tech-input {
  flex: 1;
}

.tech-input :deep(.el-input__wrapper) {
  background: transparent !important;
  box-shadow: none !important;
  border: none !important;
  padding: 12px 0;
}

.tech-input :deep(.el-input__inner) {
  color: var(--text-primary);
  font-size: 15px;
}

.tech-input :deep(.el-input__inner::placeholder) {
  color: var(--text-muted);
}

.role-select {
  width: 100%;
}

.role-select :deep(.el-input__wrapper) {
  background: transparent !important;
  box-shadow: none !important;
  border: none !important;
  padding: 0;
}

.role-select :deep(.el-input__inner) {
  color: var(--text-primary);
  font-size: 15px;
}

/* 登录按钮 */
.login-button {
  width: 100%;
  height: 52px;
  background: var(--gradient-primary);
  border: none;
  border-radius: 10px;
  font-family: var(--font-tech);
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 3px;
  color: var(--bg-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.login-button::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  transition: left 0.5s ease;
}

.login-button:hover::before {
  left: 100%;
}

.login-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 30px var(--primary-glow);
}

.btn-arrow {
  font-size: 18px;
  transition: transform 0.3s ease;
}

.login-button:hover .btn-arrow {
  transform: translateX(4px);
}

/* 切换模式 */
.toggle-mode {
  text-align: center;
  margin-top: 24px;
  color: var(--text-secondary);
  font-size: 14px;
}

.toggle-link {
  font-size: 15px;
  font-weight: 600;
  margin-left: 8px;
  color: var(--primary-color) !important;
  cursor: pointer;
}

.toggle-link:hover {
  color: var(--primary-glow) !important;
}

/* 演示账号 */
.demo-accounts {
  margin-top: 32px;
  padding: 20px;
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: 12px;
}

.demo-header {
  margin-bottom: 16px;
}

.demo-label {
  font-size: 12px;
  color: var(--text-muted);
  text-transform: uppercase;
  letter-spacing: 2px;
  font-weight: 600;
  display: block;
  text-align: center;
}

.demo-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.demo-item {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 8px;
  padding: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 12px;
}

.demo-item:hover {
  border-color: var(--primary-color);
  transform: translateY(-2px);
  box-shadow: var(--shadow-glow);
}

.demo-icon {
  font-size: 24px;
}

.demo-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid var(--primary-color);
}

.demo-info {
  flex: 1;
}

.demo-role {
  font-size: 13px;
  font-weight: 600;
  color: var(--primary-color);
  margin-bottom: 4px;
}

.demo-cred {
  font-size: 11px;
  color: var(--text-muted);
  font-family: 'Courier New', monospace;
}

/* 图片预览弹窗 */
.image-preview-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.9);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.image-preview-container {
  position: relative;
  max-width: 90%;
  max-height: 90%;
}

.preview-image {
  max-width: 100%;
  max-height: 85vh;
  object-fit: contain;
  border-radius: 12px;
  box-shadow: 0 20px 80px rgba(0, 212, 255, 0.3);
  border: 2px solid rgba(0, 212, 255, 0.4);
}

/* 响应式 */
@media (max-width: 1024px) {
  .left-section {
    display: none;
  }

  .right-section {
    flex: none;
    width: 100%;
  }
}

@media (max-width: 768px) {
  .login-box {
    padding: 32px 24px;
  }

  .features {
    grid-template-columns: 1fr;
  }
}
</style>
