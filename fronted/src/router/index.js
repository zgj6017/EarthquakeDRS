/**
 * @Author: zgj
 * @Date: 2026/6/14 09:30
 * @Description: Vue路由配置文件，定义应用的路由规则和权限控制
 **/
import { createRouter, createWebHistory } from 'vue-router'
import Layout from '@/components/Layout.vue'
import { hasPermission, getDefaultHome } from '@/utils/permissions'

// 路由配置
const routes = [
  // 登录页
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  // 主布局（需要登录）
  {
    path: '/',
    component: Layout,
    redirect: '/home',
    children: [
      {
        path: '/home',
        name: 'Home',
        component: () => import('@/views/Home.vue')          // 首页
      },
      {
        path: '/dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue')     // 灾备大盘
      },
      {
        path: '/scenarios',
        name: 'Scenarios',
        component: () => import('@/views/Scenarios.vue')     // 灾情场景管理
      },
      {
        path: '/configs',
        name: 'Configs',
        component: () => import('@/views/Configs.vue')       // 灾备配置管理
      },
      {
        path: '/drills',
        name: 'Drills',
        component: () => import('@/views/Drills.vue')        // 演练管理列表
      },
      {
        path: '/drills/:id',
        name: 'DrillDetail',
        component: () => import('@/views/DrillDetail.vue')   // 演练详情页
      },
      {
        path: '/metrics',
        name: 'Metrics',
        component: () => import('@/views/Metrics.vue')       // 监控指标
      },
      {
        path: '/backups',
        name: 'Backups',
        component: () => import('@/views/Backups.vue')       // 备份管理
      },
      {
        path: '/scores',
        name: 'Scores',
        component: () => import('@/views/Scores.vue')        // 能力评分
      },
      {
        path: '/simulate',
        name: 'Simulate',
        component: () => import('@/views/Simulate.vue')      // 故障模拟
      },
      {
        path: '/users',
        name: 'Users',
        component: () => import('@/views/Users.vue')         // 用户管理
      }
    ]
  },
  // 404重定向
  {
    path: '/:pathMatch(.*)*',
    redirect: '/home'
  }
]

// 创建路由实例
const router = createRouter({
  history: createWebHistory(),  // 使用HTML5 history模式
  routes
})

/**
 * 路由守卫（全局前置守卫）
 * 负责登录验证和权限检查
 */
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const userStr = localStorage.getItem('user')
  const publicPaths = ['/login']

  // 如果是公开路径，放行
  if (publicPaths.includes(to.path)) {
    if (token && userStr) {
      const user = JSON.parse(userStr)
      const defaultHome = getDefaultHome(user.role)
      // 避免无限重定向：如果已经在默认首页，直接放行
      if (to.path === defaultHome) {
        next()
      } else {
        next(defaultHome)
      }
    } else {
      next()
    }
    return
  }

  // 检查登录状态
  if (!token) {
    next('/login')
    return
  }

  // 检查用户信息
  if (!userStr) {
    next('/login')
    return
  }

  // 检查角色权限
  const user = JSON.parse(userStr)
  if (hasPermission(user.role, to.path)) {
    next()
  } else {
    // 权限不足，跳转到默认首页
    const defaultHome = getDefaultHome(user.role)
    // 避免无限重定向：如果目标已经是默认首页，说明权限配置有问题，直接放行
    if (to.path === defaultHome) {
      next()
    } else {
      next(defaultHome)
    }
  }
})

export default router
