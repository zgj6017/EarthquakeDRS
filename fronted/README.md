# 前端项目说明

地震灾备演练与应急管理系统 - 前端项目

## 🚀 快速开始

### 环境要求

- Node.js 16+ 
- npm 或 yarn

### 安装依赖

```bash
npm install
```

### 开发模式运行

```bash
npm run dev
```

前端服务将在 `http://localhost:5173` 启动

### 生产环境构建

```bash
npm run build
```

构建产物将输出到 `dist` 目录

## 📁 项目结构

```
fronted/
├── public/                 # 静态资源
├── src/
│   ├── views/             # 页面组件
│   │   ├── Login.vue      # 登录页
│   │   ├── Register.vue   # 注册页
│   │   ├── Dashboard.vue  # 灾备大盘
│   │   ├── Scenarios.vue  # 灾情场景
│   │   ├── Configs.vue    # 灾备配置
│   │   ├── Drills.vue     # 演练管理
│   │   ├── DrillDetail.vue  # 演练详情
│   │   ├── Metrics.vue    # 监控指标
│   │   ├── Backups.vue    # 备份管理
│   │   ├── Scores.vue     # 能力评分
│   │   ├── Simulate.vue   # 故障模拟
│   │   └── Users.vue      # 用户管理
│   ├── components/        # 公共组件
│   │   └── Layout.vue     # 布局组件
│   ├── router/            # 路由配置
│   │   └── index.js
│   ├── api/               # API 接口
│   │   ├── index.js       # Axios 配置
│   │   ├── user.js        # 用户接口
│   │   ├── scenario.js    # 灾情场景接口
│   │   ├── config.js      # 灾备配置接口
│   │   ├── drill.js       # 演练接口
│   │   └── score.js       # 评分接口
│   ├── utils/             # 工具类
│   │   ├── request.js     # Axios 请求封装
│   │   └── permissions.js # 权限配置工具
│   ├── App.vue            # 根组件
│   └── main.js            # 入口文件
├── index.html
├── vite.config.js
├── package.json
└── README.md
```

## 🎨 技术栈

- **框架**：Vue 3 (Composition API)
- **构建工具**：Vite
- **UI 组件库**：Element Plus
- **路由**：Vue Router 4
- **HTTP 客户端**：Axios
- **图表库**：ECharts
- **图标库**：@element-plus/icons-vue

## 🔧 配置说明

### Vite 配置

`vite.config.js` 中的主要配置：

```javascript
server: {
  port: 5173,
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true
    }
  }
}
```

### API 请求配置

`src/utils/request.js` 中的配置：

- 基础 URL：`http://localhost:8080`
- 请求超时：10000ms
- 自动添加 Authorization Header

## 🔐 路由说明

| 路径 | 页面 | 角色 |
|------|------|------|
| `/login` | 登录页 | 所有人 |
| `/register` | 注册页 | 所有人 |
| `/dashboard` | 灾备大盘 | admin, responder |
| `/scenarios` | 灾情场景 | admin |
| `/configs` | 灾备配置 | admin |
| `/drills` | 演练管理 | admin, responder |
| `/drills/:id` | 演练详情 | admin, responder |
| `/metrics` | 监控指标 | admin |
| `/backups` | 备份管理 | admin |
| `/scores` | 能力评分 | admin, responder |
| `/simulate` | 故障模拟 | admin |
| `/users` | 用户管理 | admin |

## 📝 开发规范

### 组件命名

- 使用 PascalCase 命名组件文件：`MyComponent.vue`
- 在模板中使用 kebab-case：`<my-component>`

### API 调用

统一使用 `src/api/` 目录下的接口文件：

```javascript
import { getDrills, startDrill } from '@/api/drill'

// 获取演练列表
const res = await getDrills()

// 开始演练
await startDrill(params)
```

### 权限工具

使用 `permissions.js` 中的工具函数：

```javascript
import { hasPermission, getMenusByRole } from '@/utils/permissions'

// 检查权限
if (hasPermission(userRole, '/scenarios')) {
  // 有权限
}

// 获取角色菜单
const menus = getMenusByRole(userRole)
```

## 🧪 调试技巧

### 查看 Token 和用户信息

打开浏览器控制台，输入：

```javascript
// 查看 Token
localStorage.getItem('token')

// 查看用户信息
localStorage.getItem('user')

// 清除登录状态
localStorage.removeItem('token')
localStorage.removeItem('user')
```

### 查看 API 请求

在 `request.js` 中有详细的日志输出：

- 请求发送时打印：`Request: {url} {config}`
- 响应返回时打印：`Response: {url} {data}`
- 错误时打印：`Error: {url} {error}`

## 🎯 页面功能说明

### 演练管理页面 (Drills.vue)

- **管理员**：可以看到所有演练，开始新演练，选择负责人
- **应急响应人员**：只能看到分配给自己的任务
- **负责人下拉框**：从系统中获取所有应急响应人员供选择

### 能力评分页面 (Scores.vue)

- **管理员**：可以选择集群和演练，查看所有评分
- **应急响应人员**：只能看到自己参与的演练评分

## 📚 相关文档

- [Vue 3 文档](https://cn.vuejs.org/)
- [Vite 文档](https://cn.vitejs.dev/)
- [Element Plus 文档](https://element-plus.org/)
- [项目根目录 README](../README.md)
- [路由守卫说明](../ROUTE_GUARD_GUIDE.md)

## 🔧 常见问题

### 端口被占用

修改 `vite.config.js` 中的端口：

```javascript
server: {
  port: 3000  // 修改为你想使用的端口
}
```

### API 请求失败

检查后端服务是否在 `http://localhost:8080` 运行

### 权限问题

确保已正确登录并且 Token 有效，可以尝试重新登录。
