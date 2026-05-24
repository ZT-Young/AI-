import axios from 'axios'
import router from '@/router'

const request = axios.create({
  baseURL: '/api',
  timeout: 30000
})

// Request interceptor
request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = token
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// Response interceptor
request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 200) {
      return res.data
    } else if (res.code === 401) {
      localStorage.removeItem('token')
      router.push('/login')
      alert('请先登录')
      return Promise.reject(new Error(res.message))
    } else {
      alert(res.message || '请求失败')
      return Promise.reject(new Error(res.message))
    }
  },
  error => {
    if (error.response) {
      const { status } = error.response
      if (status === 401) {
        localStorage.removeItem('token')
        router.push('/login')
        alert('登录已过期，请重新登录')
      } else if (status === 403) {
        alert('没有权限访问')
      } else if (status === 404) {
        alert('请求的资源不存在')
      } else if (status === 500) {
        alert('服务器内部错误，请稍后重试')
      } else {
        alert('请求失败 (' + status + ')')
      }
    } else if (error.code === 'ECONNABORTED') {
      alert('请求超时，请检查网络后重试')
    } else if (error.message && error.message.includes('Network Error')) {
      alert('网络连接失败，请检查网络设置')
    } else {
      alert('网络异常，请稍后重试')
    }
    return Promise.reject(error)
  }
)

export default request
