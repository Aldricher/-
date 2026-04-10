import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@sky/stores/user'
import {
  getRequestKey,
  pending,
  checkPending,
  removePending
} from './requestOptimize'
import router from '@/router/index'

const CancelToken = axios.CancelToken

let isRedirecting = false

const service = axios.create({
  baseURL: '/sky-api',
  timeout: 600000
})

// Request interceptorsd  
service.interceptors.request.use(
  (config: any) => {
    // Use store lazily to avoid pinia-not-initialized error
    let token = ''
    try {
      const userStore = useUserStore()
      token = userStore.token
    } catch {}

    if (token) {
      config.headers['token'] = token
    }

    // get 请求映射 params 参数
    if (config.method === 'get' && config.params) {
      let url = config.url + '?'
      for (const propName of Object.keys(config.params)) {
        const value = config.params[propName]
        const part = encodeURIComponent(propName) + '='
        if (value !== null && typeof value !== 'undefined') {
          if (typeof value === 'object') {
            for (const key of Object.keys(value)) {
              const params = propName + '[' + key + ']'
              const subPart = encodeURIComponent(params) + '='
              url += subPart + encodeURIComponent(value[key]) + '&'
            }
          } else {
            url += part + encodeURIComponent(value) + '&'
          }
        }
      }
      url = url.slice(0, -1)
      config.params = {}
      config.url = url
    }

    const key = getRequestKey(config)
    if (checkPending(key)) {
      const source = CancelToken.source()
      config.cancelToken = source.token
      source.cancel('重复请求')
    } else {
      pending[key] = true
    }
    return config
  },
  (error: any) => Promise.reject(error)
)

// Response interceptors
service.interceptors.response.use(
  (response: any) => {
    response.config.url = response.config.url.replace('/sky-api', '')
    const key = getRequestKey(response.config)
    removePending(key)
    
    // 统一错误处理
    if (response.data && response.data.code !== 1) {
      ElMessage.error(response.data.msg || '请求失败')
      return Promise.reject(new Error(response.data.msg || '请求失败'))
    }
    
    return response
  },
  (error: any) => {
    let message = error.message || '网络错误'
    
    if (error && error.response) {
      switch (error.response.status) {
        case 401:
          if (!isRedirecting) {
            isRedirecting = true
            message = '登录已过期，请重新登录'
            if (router.currentRoute.value.path !== '/admin/login') {
              router.push('/admin/login').finally(() => { isRedirecting = false })
            } else {
              isRedirecting = false
            }
          }
          return Promise.reject(error)
        case 403:
          message = '没有权限访问该资源'
          break
        case 404:
          message = '请求的资源不存在'
          break
        case 405:
          message = '请求方法错误'
          break
        case 500:
          message = '服务器内部错误'
          break
        case 502:
          message = '网关错误'
          break
        case 503:
          message = '服务不可用'
          break
        case 504:
          message = '网关超时'
          break
        default:
          message = `连接错误 ${error.response.status}`
      }
    } else if (error.message) {
      if (error.message.includes('timeout')) {
        message = '请求超时，请稍后重试'
      } else if (error.message.includes('Network')) {
        message = '网络连接失败，请检查网络'
      } else if (error.message.includes('重复请求')) {
        message = '请勿重复操作'
      }
    }
    
    ElMessage.error(message)
    
    if (error.config) {
      error.config.url = error.config.url.replace('/sky-api', '')
      const key = getRequestKey(error.config)
      removePending(key)
    }
    
    return Promise.reject(error)
  }
)

export default service
