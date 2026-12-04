/**
 * @Author: zgj
 * @Date: 2026/12/1 09:15
 * @Description: 权限管理工具，定义角色类型、菜单权限配置和权限检查函数
 **/

/**
 * 角色类型常量
 */
export const ROLES = {
  ADMIN: 'admin',           // 管理员
  RESPONDER: 'responder'    // 应急响应人员
}

/**
 * 菜单权限配置
 * 定义不同角色可以访问的页面路径
 */
export const MENU_PERMISSIONS = {
  [ROLES.ADMIN]: [
    '/home',
    '/dashboard',
    '/scenarios',
    '/configs',
    '/drills',
    '/metrics',
    '/backups',
    '/scores',
    '/simulate',
    '/users'
  ],
  [ROLES.RESPONDER]: [
    '/home',
    '/dashboard',
    '/drills',
    '/scores'
  ]
}

/**
 * 菜单配置
 * 定义系统所有菜单的路径、标题、图标和可访问角色
 */
export const MENUS = [
  {
    path: '/dashboard',
    title: '灾备大盘',
    icon: 'Monitor',
    roles: [ROLES.ADMIN, ROLES.RESPONDER]
  },
  {
    path: '/scenarios',
    title: '灾情场景',
    icon: 'Document',
    roles: [ROLES.ADMIN]
  },
  {
    path: '/configs',
    title: '灾备配置',
    icon: 'Setting',
    roles: [ROLES.ADMIN]
  },
  {
    path: '/drills',
    title: '演练管理',
    icon: 'VideoPlay',
    roles: [ROLES.ADMIN, ROLES.RESPONDER]
  },
  {
    path: '/metrics',
    title: '监控指标',
    icon: 'DataLine',
    roles: [ROLES.ADMIN]
  },
  {
    path: '/backups',
    title: '备份管理',
    icon: 'FolderOpened',
    roles: [ROLES.ADMIN]
  },
  {
    path: '/scores',
    title: '能力评分',
    icon: 'Trophy',
    roles: [ROLES.ADMIN, ROLES.RESPONDER]
  },
  {
    path: '/simulate',
    title: '故障模拟',
    icon: 'Warning',
    roles: [ROLES.ADMIN]
  },
  {
    path: '/users',
    title: '用户管理',
    icon: 'User',
    roles: [ROLES.ADMIN]
  }
]

/**
 * 检查角色是否有权限访问路径
 * @param {String} role - 用户角色
 * @param {String} path - 访问路径
 * @returns {Boolean} - 是否有权限
 */
export function hasPermission(role, path) {
  const allowedPaths = MENU_PERMISSIONS[role] || []
  // 特殊处理drill详情页（动态路由）
  if (path.startsWith('/drills/')) {
    return allowedPaths.includes('/drills')
  }
  return allowedPaths.includes(path)
}

/**
 * 根据角色过滤菜单
 * @param {String} role - 用户角色
 * @returns {Array} - 该角色可访问的菜单列表
 */
export function getMenusByRole(role) {
  return MENUS.filter(menu => menu.roles.includes(role))
}

/**
 * 获取角色的默认首页
 * @param {String} role - 用户角色
 * @returns {String} - 默认首页路径
 */
export function getDefaultHome(role) {
  return '/home'
}
