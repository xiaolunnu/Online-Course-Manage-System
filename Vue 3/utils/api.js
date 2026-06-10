/**
 * 统一 HTTP 请求模块
 * 所有接口请求通过此模块发出，API 基础地址可通过环境变量配置
 *
 * 使用方法:
 *   import api from '@/utils/api'
 *   const res = await api.get('/recommendCourse')
 *   const res = await api.post('/login', { username, password })
 *
 * 环境变量:
 *   VUE_APP_API_BASE_URL — 后端 API 基础地址，默认为 http://localhost:8080
 */

import axios from 'axios'

const api = axios.create({
  baseURL: process.env.VUE_APP_API_BASE_URL || 'http://localhost:8080',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器 — 自动携带 token
api.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => Promise.reject(error)
)

// 响应拦截器 — 统一错误处理
api.interceptors.response.use(
  response => response,
  error => {
    if (error.response) {
      const { status, data } = error.response
      if (status === 401) {
        // Token 失效，清除登录状态
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        // 跳转到登录页（不强制，由业务层决定）
        console.warn('[API] 认证失败，请重新登录')
      }
      return Promise.reject(new Error(data?.message || `请求失败: ${status}`))
    }
    return Promise.reject(new Error('网络错误，请检查网络连接'))
  }
)

export default api
