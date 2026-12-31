import axios from 'axios'
import { ElMessage } from 'element-plus'

// 统一的 axios 实例：baseURL 为 /api，开发环境由 vite 代理到后端
const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器：自动在请求头带上 token
request.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截器：统一处理 { code, message, data } 格式
request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code === 200) {
      return res.data
    }
    if (res.code === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      window.location.href = '/login'
    }
    ElMessage.error(res.message || '请求失败')
    return Promise.reject(new Error(res.message || '请求失败'))
  },
  (error) => {
    const status = error.response && error.response.status
    const message =
      (error.response && error.response.data && error.response.data.message) ||
      '网络异常，请稍后重试'
    if (status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      window.location.href = '/login'
    }
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

export default request
