# 认证与路由守卫说明

本文档详细说明系统的认证机制和路由守卫实现。

## 🔐 认证机制

### JWT 认证流程

系统使用 JWT (JSON Web Token) 进行身份认证：

1. **登录**：用户使用用户名密码登录
2. **获取 Token**：后端验证通过后返回 JWT Token
3. **存储 Token**：前端将 Token 存储在 `localStorage` 中
4. **携带 Token**：每次 API 请求时在 `Authorization` Header 中携带 Token
5. **验证 Token**：后端拦截器验证 Token 有效性

### Token 存储位置

```javascript
// localStorage 中存储的键
token: 'eyJhbGciOiJIUzI1NiIs...'  // JWT Token
user: '{"userId":1,"username":"admin","role":"admin","realName":"系统管理员"}'  // 用户信息
```

## 🚧 路由守卫

### 前端路由守卫 (Vue Router)

路由守卫在 `fronted/src/router/index.js` 中实现，主要功能：

#### 1. 认证检查

```javascript
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token');
  
  // 公开页面（登录页）直接放行
  if (to.path === '/login') {
    if (token) {
      // 已登录用户跳转到首页
      const user = JSON.parse(localStorage.getItem('user') || '{}');
      const defaultHome = getDefaultHome(user.role);
      next(defaultHome);
    } else {
      next();
    }
    return;
  }
  
  // 未登录用户跳转到登录页
  if (!token) {
    next('/login');
    return;
  }
  
  // ... 继续权限检查
});
```

#### 2. 角色权限检查

系统有两种角色：
- `admin` - 系统管理员
- `responder` - 应急响应人员

权限配置在 `fronted/src/utils/permissions.js`：

```javascript
// 各角色允许访问的路径
MENU_PERMISSIONS = {
  admin: [
    '/dashboard', '/scenarios', '/configs', '/drills', '/metrics', 
    '/backups', '/scores', '/simulate', '/users'
  ],
  responder: [
    '/dashboard', '/drills', '/scores'
  ]
}
```

#### 3. 无权限处理

如果用户尝试访问无权限的路径，会自动跳转到该角色的默认首页：

- `admin` → `/dashboard` (灾备大盘)
- `responder` → `/drills` (我的任务)

### 后端拦截器

后端使用 Spring 拦截器验证 Token：

#### 拦截器配置

拦截器类：`backend/src/main/java/com/zhilian/backend/config/AuthInterceptor.java`

```java
@Override
public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
    // 跳过登录、注册接口
    String path = request.getRequestURI();
    if (path.contains("/user/login") || path.contains("/user/register")) {
        return true;
    }
    
    // 验证 Token
    String authHeader = request.getHeader("Authorization");
    if (authHeader == null || !authHeader.startsWith("Bearer ")) {
        response.setStatus(401);
        return false;
    }
    
    // 验证 Token 有效性...
    return true;
}
```

#### 拦截器注册

在 `WebMvcConfig.java` 中注册：

```java
@Override
public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(authInterceptor)
            .addPathPatterns("/**")
            .excludePathPatterns("/user/login", "/user/register");
}
```

## 🔄 前端请求拦截

Axios 请求拦截器在 `fronted/src/utils/request.js` 中：

```javascript
// 请求拦截器 - 自动添加 Token
request.interceptors.request.use(config => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// 响应拦截器 - 处理 401 错误
request.interceptors.response.use(
  response => response,
  error => {
    if (error.response?.status === 401) {
      // Token 失效，清除登录信息
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      router.push('/login');
    }
    return Promise.reject(error);
  }
);
```

## 👥 菜单权限控制

侧边栏菜单根据用户角色动态显示，在 `Layout.vue` 中实现：

```javascript
const filteredMenus = computed(() => {
  const menus = getMenusByRole(user.value?.role);
  return menus.map(menu => ({
    ...menu,
    icon: iconMap[menu.icon]
  }));
});
```

### 菜单配置

菜单配置在 `permissions.js` 中：

```javascript
MENUS = [
  { path: '/dashboard', title: '灾备大盘', icon: 'Monitor', roles: ['admin', 'responder'] },
  { path: '/scenarios', title: '灾情场景', icon: 'Document', roles: ['admin'] },
  { path: '/configs', title: '灾备配置', icon: 'Setting', roles: ['admin'] },
  { path: '/drills', title: '演练管理', icon: 'VideoPlay', roles: ['admin', 'responder'] },
  // ...
]
```

## ❓ 常见问题

### Q: 为什么我直接输入 URL 不需要登录就能进？

A: 可能是浏览器还保存着之前的 Token。请按以下步骤清除：

1. 打开浏览器开发者工具 (F12)
2. 切换到 "Application" (Chrome) 或 "存储" (Firefox) 标签
3. 在左侧找到 "Local Storage" → 选择您的网站
4. 删除 `token` 和 `user` 两项
5. 刷新页面

或者在浏览器控制台执行：

```javascript
localStorage.removeItem('token');
localStorage.removeItem('user');
location.reload();
```

### Q: Token 有效期是多久？

A: 系统使用模拟 Token，在 `UserService.java` 中生成，有效期为：

```java
// 模拟 Token 有效期为 24 小时
String token = "mock-jwt-token-" + System.currentTimeMillis();
```

### Q: 应急响应人员能看到什么数据？

A: 
- **演练列表**：仅能看到 `assignee` 为自己的演练
- **演练详情**：可查看分配给自己的演练详情
- **能力评分**：仅能看到自己参与的演练评分
- **操作权限**：仅能执行分配给自己的演练的切换和结束操作

### Q: 如何切换用户？

A: 点击页面右上角的"退出"按钮，会清除 Token 并跳转到登录页。

### Q: 路由守卫是在前端还是后端？

A: 两者都有：
- **前端路由守卫**：控制页面访问，提升用户体验
- **后端拦截器**：保护 API 接口，是真正的安全防线

前端验证只是辅助，**所有敏感操作都必须经过后端验证**！

## 📊 安全检查清单

- [x] 所有 API （除登录/注册）都需要 Token
- [x] 路由访问有角色权限检查
- [x] Token 过期自动清除并跳转登录
- [x] 敏感操作有二次确认
- [x] 用户数据按角色过滤显示

## 🔧 相关文件

| 文件 | 说明 |
|------|------|
| `fronted/src/router/index.js` | 路由配置与守卫 |
| `fronted/src/utils/permissions.js` | 权限配置工具 |
| `fronted/src/utils/request.js` | Axios 请求拦截 |
| `fronted/src/components/Layout.vue` | 侧边栏菜单 |
| `backend/src/main/java/com/zhilian/backend/config/AuthInterceptor.java` | 后端 Token 拦截器 |
| `backend/src/main/java/com/zhilian/backend/config/WebMvcConfig.java` | 拦截器注册配置 |
