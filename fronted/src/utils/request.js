/**
 * @Author: zgj
 * @Date: 2026/12/1 09:00
 * @Description: 封装axios请求工具，统一处理请求拦截、响应拦截和错误处理
 **/
import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

// 创建axios实例
const request = axios.create({
  baseURL: 'http://localhost:8080/api',  // 后端API基础路径
  timeout: 60000                          // 请求超时时间（毫秒）
})

/**
 * 请求拦截器
 * 在发送请求之前做一些处理，如添加token
 */
request.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers['Authorization'] = `Bearer ${token}`
  }
  return config
})

/**
 * 响应拦截器
 * 统一处理响应结果和错误
 */
request.interceptors.response.use(
  response => {
    // 直接返回响应数据
    return response.data
  },
  error => {
    if (error.response) {
      const { status, data } = error.response

      // 401: 未授权，跳转登录页
      if (status === 401) {
        const currentPath = window.location.pathname
        // 如果已经在登录页面，不显示错误提示，避免重复弹出
        if (currentPath !== '/login') {
          localStorage.removeItem('token')
          localStorage.removeItem('user')
          ElMessage.error('登录已过期，请重新登录')
          router.push('/login')
        }
      } else if (status === 403) {
        ElMessage.error('没有权限访问该资源')
      } else if (status === 500) {
        ElMessage.error('服务器错误')
      } else {
        ElMessage.error(data?.msg || data?.message || '请求失败')
      }
    } else {
      ElMessage.error('网络错误，请检查网络连接')
    }
    return Promise.reject(error)
  }
)

export default request
