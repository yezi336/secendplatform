/**
 * Axios 封装：统一 baseURL、JWT 头、后端 ResultVO 解析与错误时跳转。
 */
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import router from '@/router'

function isAuthApiRequest(config = {}) {
  const url = config.url || ''
  return url.startsWith('/auth/')
}

function shouldRedirectForCode(code, config = {}) {
  if (code === 403 && isAuthApiRequest(config)) {
    return false
  }
  return true
}

// 创建axios实例
const service = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json;charset=UTF-8'
  }
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    const userStore = useUserStore()
    // multipart 需由浏览器自动带 boundary，不能沿用默认 application/json
    if (config.data instanceof FormData) {
      delete config.headers['Content-Type']
    }
    // 认证相关接口允许匿名访问，避免携带历史无效token导致被后端拦截
    if (userStore.token && !isAuthApiRequest(config)) {
      config.headers['Authorization'] = `Bearer ${userStore.token}`
    }
    return config
  },
  error => {
    console.error('Request error:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    const res = response.data
    
    // 根据后端返回的code判断
    if (res.code === 200) {
      // 注意：res.data 可能是 false/0/''，不能用 || 回退，否则会把布尔 false 误判为“无数据”
      return Object.prototype.hasOwnProperty.call(res, 'data') ? res.data : res
    } else {
      // 错误处理
      const message = res.message || '请求失败'
      ElMessage({
        message: message,
        type: 'error',
        duration: 5 * 1000
      })
      
      // 特殊状态码处理
      switch (res.code) {
        case 401:
          // token过期，清除用户信息并跳转到登录页
          const userStore = useUserStore()
          userStore.clearUser()
          router.push('/login')
          break
        case 403:
          if (shouldRedirectForCode(403, response.config)) {
            router.push('/403')
          }
          break
        case 404:
          router.push('/404')
          break
      }
      
      return Promise.reject(new Error(message))
    }
  },
  error => {
    console.error('Response error:', error)
    
    let message = '请求失败'
    const serverMessage = error?.response?.data?.message
    if (error.response) {
      switch (error.response.status) {
        case 400:
          message = serverMessage || '请求参数错误'
          break
        case 401:
          message = serverMessage || '登录已过期，请重新登录'
          const userStore = useUserStore()
          userStore.clearUser()
          router.push('/login')
          break
        case 403:
          message = serverMessage || '权限不足'
          if (shouldRedirectForCode(403, error.config)) {
            router.push('/403')
          }
          break
        case 404:
          message = serverMessage || '请求的资源不存在'
          router.push('/404')
          break
        case 500:
          message = serverMessage || '服务器内部错误'
          break
        case 502:
          message = serverMessage || '网关错误'
          break
        case 503:
          message = serverMessage || '服务不可用'
          break
        default:
          message = serverMessage || message
          break
      }
    } else if (error.request) {
      message = '网络连接失败，请检查网络设置'
    } else {
      message = error.message
    }
    
    ElMessage({
      message: message,
      type: 'error',
      duration: 5 * 1000
    })
    
    return Promise.reject(error)
  }
)

export default service
