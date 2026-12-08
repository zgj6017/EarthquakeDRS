/**
 * @Author: zgj
 * @Date: 2026/6/14 08:30
 * @Description: Vue应用入口文件，初始化应用实例并配置全局依赖
 **/
import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import './assets/main.css'

// 创建Vue应用实例
const app = createApp(App)

// 注册所有Element Plus图标组件
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 使用路由
app.use(router)

// 使用Element Plus组件库
app.use(ElementPlus)

// 将应用挂载到DOM元素
app.mount('#app')
