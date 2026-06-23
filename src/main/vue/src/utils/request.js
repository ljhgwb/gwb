import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000,
  withCredentials: true
})

request.interceptors.response.use(
  response => {
    const data = response.data
    if (data.code === 401) {
      window.location.href = '/#/login'
      return Promise.reject(new Error(data.message || '请先登录'))
    }
    return data
  },
  error => {
    if (error.response?.status === 401) {
      window.location.href = '/#/login'
    }
    ElMessage.error(error.response?.data?.message || '网络错误')
    return Promise.reject(error)
  }
)

export default request