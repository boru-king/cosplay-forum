import axios from 'axios'
import { ElMessage } from 'element-plus'

const baseURL = import.meta.env.DEV ? 'http://localhost:8080/api' : '/api'
const request = axios.create({
  baseURL,
  timeout: 10000
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    // 从localStorage直接获取token，避免循环依赖
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 0) {
      return res.data
    } else {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
  },
  async error => {
    if (error.response) {
      const { status, data } = error.response
      if (status === 401) {
        // 动态导入避免循环依赖
        const { useUserStore } = await import('@/stores/user')
        const userStore = useUserStore()
        userStore.logout()
        ElMessage.error('登录已过期，请重新登录')
      } else if (status === 403) {
        const token = localStorage.getItem('token')
        // 账号被封禁或禁用（后端返回 code=40301）
        if (data?.code === 40301) {
          const { useUserStore } = await import('@/stores/user')
          const userStore = useUserStore()
          userStore.logout()
          ElMessage.error(data?.message || '账号已被封禁或禁用')
          const { default: router } = await import('@/router')
          router.push('/appeals/account')
        } else {
          if (!token) {
            ElMessage.error('请先登录')
            const { default: router } = await import('@/router')
            router.push('/login')
          } else {
            ElMessage.error(data?.message || '没有权限，请检查登录状态')
          }
        }
      } else {
        ElMessage.error(data?.message || '请求失败')
      }
    } else {
      ElMessage.error('网络错误，请稍后重试')
    }
    return Promise.reject(error)
  }
)

export default request
